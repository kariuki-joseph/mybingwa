package com.onebingwa.app.transactions.engine.advanced

import android.accessibilityservice.AccessibilityService
import android.annotation.SuppressLint
import android.content.ClipData
import android.content.ClipboardManager
import android.os.Bundle
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import com.onebingwa.app.devices.domain.registry.repository.CurrentDeviceRepository
import com.onebingwa.app.transactions.engine.utils.UssdUtils
import com.onebingwa.app.domain.enums.ProcessingMode
import com.onebingwa.app.transactions.ussd.domain.enums.UssdSessionState
import com.onebingwa.app.offers.domain.enums.InputMode
import com.onebingwa.app.offers.domain.enums.StepType
import com.onebingwa.app.offers.domain.model.OfferStep
import com.onebingwa.app.offers.domain.model.alternatePhoneNumberKey
import com.onebingwa.app.offers.domain.model.isPhoneNumberInput
import com.onebingwa.app.offers.domain.model.processDynamicInput
import com.onebingwa.app.settings.domain.repository.AccessibilityRepository
import com.onebingwa.app.settings.domain.repository.SettingsRepository
import com.onebingwa.app.transactions.ussd.domain.enums.OfferStepState
import com.onebingwa.app.transactions.ussd.domain.enums.StepAction
import com.onebingwa.app.transactions.ussd.domain.repository.OfferSession
import com.onebingwa.app.transactions.ussd.domain.repository.UssdSessionManager
import com.onebingwa.app.transactions.ussd.domain.repository.UssdStepsRepository
import com.onebingwa.app.transactions.ussd.domain.utils.OfferScanner
import com.onebingwa.app.offers.domain.port.outbound.OfferVerificationPort
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import java.util.Locale
import javax.inject.Inject

@SuppressLint("AccessibilityPolicy")
@AndroidEntryPoint
class UssdAccessibilityService : AccessibilityService() {
    @Inject
    lateinit var ussdStepsRepository: UssdStepsRepository

    @Inject
    lateinit var sessionManager: UssdSessionManager

    @Inject
    lateinit var accessibilityRepository: AccessibilityRepository

    @Inject
    lateinit var settingsRepository: SettingsRepository

    @Inject
    lateinit var currentDeviceRepository: CurrentDeviceRepository

    @Inject
    lateinit var offerSession: OfferSession

    @Inject
    lateinit var offerScanner: OfferScanner

    @Inject
    lateinit var offerVerificationPort: OfferVerificationPort

    private val serviceJob = Job()
    private val serviceScope = CoroutineScope(Dispatchers.Main + serviceJob)

    companion object {
        val ALLOWED_DIALER_PACKAGES = setOf(
            "com.android.dialer",
            "com.google.android.dialer",
            "com.samsung.android.dialer",
            "com.android.phone",
            "com.android.incallui",
            "com.android.contacts",
            "com.motorola.dialer",
            "com.lge.dialer",
            "com.hb.dialer.free",
            "com.modoohut.dialer",
            "com.contapps.android.dialer",
            "com.truecaller",
            "com.truecaller.callerid.callername",
            "com.shsh.android.atakephone",
            "com.luz.contactdialer",
            "com.ivp.call.screen",
            "com.transsion.smartcaller",
            "com.artostolab.voicedialer",
            "com.revesoft.mobiledialer.plus2call.onyx"
        )

        private val SYSTEM_DIALOG_TEXTS = setOf(
            "Pop-up window", "Carrier info"
        )

        private val BUTTON_TEXTS = listOf("send", "ok", "close", "cancel", "back", "got it", "done")
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) return
        if (!sessionManager.isSessionActive()) return
        val pkg = event.packageName?.toString() ?: return
        if (!ALLOWED_DIALER_PACKAGES.contains(pkg)) return
        if (settingsRepository.processingMode.value != ProcessingMode.ADVANCED) return

        val currentDevice = currentDeviceRepository.currentDevice.value
        if (currentDevice.isMIUI || currentDevice.isXiaomi || currentDevice.isEMUI) {
            if (event.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return
        }

        if (!isUSSDWidget(event)) return

        val hasInputField = hasInputField(event)

        if (hasInputField) {
            if (offerSession.isActive()) {
                val screenText = collectAllTexts(event).joinToString("\n")
                var currentStep = offerSession.currentStep()

                if (currentStep == null || offerSession.isComplete()) {
                    val response = getFinalResponse(event)
                    dismissCurrentDialog(event)
                    completeSessionAfterSteps(response)
                } else {
                    val isInvalidPhoneNumber =
                        currentStep.isPhoneNumberInput() && offerScanner.isInvalidChoice(screenText)
                    if (!isInvalidPhoneNumber &&
                        offerSession.currentStepState() == OfferStepState.AWAITING_RESPONSE
                    ) {
                        offerSession.moveToNextStep()
                        currentStep = offerSession.currentStep()
                    }

                    if (currentStep == null || offerSession.isComplete()) {
                        val response = getFinalResponse(event)
                        dismissCurrentDialog(event)
                        completeSessionAfterSteps(response)
                    } else {
                        val inputValue = when (currentStep.type) {
                            StepType.SELECT -> {
                                val action =
                                    offerScanner.findAction(screenText, currentStep.pattern ?: "")
                                when (action) {
                                    is StepAction.TargetFound -> {
                                        if (offerSession.currentStepState() == OfferStepState.PAGINATING) {
                                            offerSession.setCurrentStepState(OfferStepState.IDLE)
                                        }
                                        action.index
                                    }

                                    is StepAction.More -> {
                                        offerSession.incrementPagination()
                                        offerSession.setCurrentStepState(OfferStepState.PAGINATING)
                                        action.index
                                    }

                                    else -> null
                                }
                            }

                            StepType.INPUT -> {
                                if (isInvalidPhoneNumber) {
                                    val alternateKey = currentStep.alternatePhoneNumberKey()
                                    val alternateStep = alternateKey?.let {
                                        currentStep.copy(inputKey = it)
                                    }
                                    if (alternateStep == null ||
                                        !offerSession.substituteCurrentStep(alternateStep)
                                    ) {
                                        null
                                    } else {
                                        offerSession.setCurrentStepState(OfferStepState.AWAITING_RESPONSE)
                                        resolveStepInput(offerSession.currentStep()!!)
                                    }
                                } else {
                                    if (currentStep.isPhoneNumberInput()) {
                                        offerSession.setCurrentStepState(OfferStepState.AWAITING_RESPONSE)
                                    }
                                    resolveStepInput(currentStep)
                                }
                            }
                        }

                        if (inputValue != null) {
                            enterText(event, inputValue)
                            clickButton(event, "SEND")
                            if (offerSession.currentStepState() == OfferStepState.IDLE) {
                                offerSession.moveToNextStep()
                            }
                        } else {
                            completeSessionWithResponse(event)
                        }
                    }
                }
            } else {
                // Use regular UssdStepsRepository (existing logic)
                if (ussdStepsRepository.isEmpty()) {
                    val response = getFinalResponse(event)
                    dismissCurrentDialog(event)
                    completeSession(response)
                } else {
                    val currentStep = ussdStepsRepository.pollStep()!!
                    enterText(event, currentStep)
                    clickButton(event, "SEND")
                }
            }
            return
        }

        if (isFinalDialog(event)) {
            val finalResponse = getFinalResponse(event)
            clickFinalDialogButton(event)
            if (offerSession.isDryRun()) {
                completeSessionAfterSteps(finalResponse)
            } else {
                completeSession(finalResponse)
            }
            return
        }
    }

    override fun onInterrupt() {}

    private fun resolveStepInput(step: OfferStep): String? {
        return when (step.inputMode) {
            InputMode.STATIC -> step.inputValue
            InputMode.DYNAMIC -> {
                sessionManager.getCurrentTransaction()?.let { step.processDynamicInput(it) }
            }

            null -> null
        }
    }

    private fun collectAllTexts(event: AccessibilityEvent): List<String> {
        val eventTexts = event.text.map { it.toString().trim() }.filter { it.isNotEmpty() }

        val rootNode = rootInActiveWindow
        val rootTexts = mutableListOf<String>()
        if (rootNode != null) {
            val rootNodes = mutableListOf<AccessibilityNodeInfo>()
            extractNodes(rootNodes, rootNode)
            rootNodes.forEach { node ->
                val nodeText = node.text?.toString()?.trim()
                val contentDesc = node.contentDescription?.toString()?.trim()
                val hint = node.hintText?.toString()?.trim()
                if (!nodeText.isNullOrEmpty()) rootTexts.add(nodeText)
                if (!contentDesc.isNullOrEmpty()) rootTexts.add(contentDesc)
                if (!hint.isNullOrEmpty()) rootTexts.add(hint)
            }
        }

        val nodes = getNodes(event)
        val nodeTexts = mutableListOf<String>()
        nodes.forEach { node ->
            val nodeText = node.text?.toString()?.trim()
            val contentDesc = node.contentDescription?.toString()?.trim()
            val hint = node.hintText?.toString()?.trim()
            if (!nodeText.isNullOrEmpty()) nodeTexts.add(nodeText)
            if (!contentDesc.isNullOrEmpty()) nodeTexts.add(contentDesc)
            if (!hint.isNullOrEmpty()) nodeTexts.add(hint)
        }

        return (eventTexts + rootTexts + nodeTexts).filter { it.isNotEmpty() && it !in SYSTEM_DIALOG_TEXTS }
            .distinct()
    }

    private fun isUSSDWidget(event: AccessibilityEvent): Boolean {
        val allTexts = collectAllTexts(event)
        return allTexts.any { text ->
            val lowerText = text.lowercase(Locale.getDefault())
            BUTTON_TEXTS.any { buttonText -> buttonText == lowerText }
        }
    }

    private fun isFinalDialog(event: AccessibilityEvent): Boolean {
        val nodes = getNodes(event)
        val buttonCount = nodes.count { node -> isButton(node) }

        return buttonCount == 1
    }

    private fun hasInputField(event: AccessibilityEvent): Boolean {
        return getNodes(event).any { node ->
            node.isEditable && node.isFocusable && node.isEnabled
        }
    }

    private fun isButton(node: AccessibilityNodeInfo): Boolean {
        return node.className?.toString()?.lowercase(Locale.getDefault())
            ?.contains("button") == true
    }

    private fun enterText(event: AccessibilityEvent, text: String) {
        val arguments = Bundle().apply {
            putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, text)
        }

        for (node in getNodes(event)) {
            if (node.isEditable && node.isFocusable && node.isEnabled) {
                if (!node.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, arguments)) {
                    val clipboardManager = getSystemService(CLIPBOARD_SERVICE) as ClipboardManager
                    clipboardManager.setPrimaryClip(ClipData.newPlainText("text", text))
                    node.performAction(AccessibilityNodeInfo.ACTION_PASTE)
                }
                break
            }
        }
    }

    private fun clickButton(event: AccessibilityEvent, action: String) {
        val nodes = getNodes(event)
        val buttons = nodes.filter { isButton(it) }

        if (buttons.isEmpty()) return

        when (action) {
            "SEND" -> buttons.lastOrNull()?.performAction(AccessibilityNodeInfo.ACTION_CLICK)
            "CANCEL" -> if (buttons.size > 1) buttons[buttons.size - 2].performAction(
                AccessibilityNodeInfo.ACTION_CLICK
            )
        }
    }

    private fun clickFinalDialogButton(event: AccessibilityEvent) {
        val buttons = getNodes(event).filter { isButton(it) }
        buttons.firstOrNull()?.performAction(AccessibilityNodeInfo.ACTION_CLICK)
    }

    private fun dismissCurrentDialog(event: AccessibilityEvent) {
        val nodes = getNodes(event)
        nodes.asSequence().filter { isButton(it) }.filter { button ->
            BUTTON_TEXTS.any { text ->
                button.text?.toString()?.lowercase(Locale.getDefault())?.contains(text) == true
            }
        }.forEach { button ->
            button.performAction(AccessibilityNodeInfo.ACTION_CLICK)
        }
    }

    private fun dismissAllDialogs() {
        val rootNode = rootInActiveWindow ?: return
        val nodes = mutableListOf<AccessibilityNodeInfo>()
        extractNodes(nodes, rootNode)

        nodes.asSequence().filter { isButton(it) }.filter { button ->
            BUTTON_TEXTS.any { text ->
                button.text?.toString()?.lowercase(Locale.getDefault()) == text
            }
        }.forEach { button ->
            button.performAction(AccessibilityNodeInfo.ACTION_CLICK)
        }
    }


    private fun getNodes(event: AccessibilityEvent): List<AccessibilityNodeInfo> {
        val nodes = mutableListOf<AccessibilityNodeInfo>()
        event.source?.let { extractNodes(nodes, it) }
        return nodes
    }

    private fun extractNodes(
        nodes: MutableList<AccessibilityNodeInfo>,
        node: AccessibilityNodeInfo,
    ) {
        nodes.add(node)
        for (i in 0 until node.childCount) {
            val child = node.getChild(i)
            if (child != null) {
                extractNodes(nodes, child)
            }
        }
    }

    private fun getFinalResponse(event: AccessibilityEvent): String {
        val combinedTexts = collectAllTexts(event)
        val responseTexts = combinedTexts.filterNot { text ->
            val lowerText = text.lowercase(Locale.getDefault()).trim()
            BUTTON_TEXTS.any { buttonText -> lowerText == buttonText }
        }
        return responseTexts.joinToString(" ").trim()
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        serviceScope.launch {
            accessibilityRepository.notifyAccessibilityServiceConnected()

            currentDeviceRepository.detectCurrentDevice()

            sessionManager.sessionStateFlow.collect { state ->
                if (state == null) {
                    dismissAllDialogs()
                }

                when (state) {
                    is UssdSessionState.Success,
                    is UssdSessionState.Failure -> {
                        dismissAllDialogs()
                    }

                    else -> {}
                }
            }
        }
    }

    private fun completeSessionAfterSteps(finalResponse: String) {
        dismissAllDialogs()
        if (offerSession.isDryRun()) {
            // Truncated path finished — treat as dry-run success regardless of wording.
            sessionManager.completeSession(UssdSessionState.Success(finalResponse))
            return
        }
        completeSession(finalResponse)
    }

    private fun completeSession(finalResponse: String) {
        dismissAllDialogs()

        val offerCode = resolveCurrentOfferCode()
        if (UssdUtils.isSuccessfulResponse(finalResponse, offerCode)) {
            sessionManager.completeSession(UssdSessionState.Success(finalResponse))
        } else {
            sessionManager.completeSession(UssdSessionState.Failure(finalResponse))
        }
    }

    private fun resolveCurrentOfferCode(): String? {
        val offerId = sessionManager.getCurrentTransaction()?.offer?.id ?: return null
        return offerVerificationPort.findByOfferIdSync(offerId)?.code
    }

    private fun completeSessionWithResponse(event: AccessibilityEvent) {
        val response = getFinalResponse(event)
        dismissCurrentDialog(event)
        if (offerSession.isDryRun()) {
            dismissAllDialogs()
            sessionManager.completeSession(
                UssdSessionState.Failure(response.ifBlank { "Step did not match expected pattern" }),
            )
            return
        }
        completeSession(response)
    }

    override fun onDestroy() {
        super.onDestroy()
        serviceScope.launch {
            accessibilityRepository.postAccessibilityServiceStatus(false)
            serviceJob.cancel()
        }
    }
}