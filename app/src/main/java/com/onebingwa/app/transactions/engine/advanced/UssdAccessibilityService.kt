package com.onebingwa.app.transactions.engine.advanced

import android.accessibilityservice.AccessibilityService
import android.annotation.SuppressLint
import android.content.ClipData
import android.content.ClipboardManager
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.HandlerThread
import android.os.Process
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import com.onebingwa.app.devices.domain.registry.repository.CurrentDeviceRepository
import com.onebingwa.app.domain.enums.ProcessingMode
import com.onebingwa.app.offers.domain.enums.InputMode
import com.onebingwa.app.offers.domain.enums.StepType
import com.onebingwa.app.offers.domain.model.OfferStep
import com.onebingwa.app.settings.domain.repository.AccessibilityRepository
import com.onebingwa.app.settings.domain.repository.SettingsRepository
import com.onebingwa.app.transactions.domain.model.DialInputsStore
import com.onebingwa.app.successpatterns.application.ports.inbound.ClassifyUssdSuccess
import com.onebingwa.app.transactions.application.service.ReportTransactionProgress
import com.onebingwa.app.transactions.ussd.domain.enums.OfferStepState
import com.onebingwa.app.transactions.ussd.domain.enums.StepAction
import com.onebingwa.app.transactions.ussd.domain.enums.UssdSessionState
import com.onebingwa.app.transactions.ussd.domain.repository.OfferSession
import com.onebingwa.app.transactions.ussd.domain.repository.UssdSessionManager
import com.onebingwa.app.transactions.ussd.domain.repository.UssdStepsRepository
import com.onebingwa.app.transactions.ussd.domain.utils.OfferScanner
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.util.Locale
import java.util.concurrent.atomic.AtomicReference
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
    lateinit var dialInputsStore: DialInputsStore

    @Inject
    lateinit var classifyUssdSuccess: ClassifyUssdSuccess

    @Inject
    lateinit var reportProgress: ReportTransactionProgress

    private val serviceJob = SupervisorJob()
    private val serviceScope = CoroutineScope(serviceJob + Dispatchers.Main.immediate)

    /** Dedicated worker thread for tree walks / parsing / performAction — never Main. */
    private var workerThread: HandlerThread? = null
    private var workerHandler: Handler? = null

    /** Latest pending event; older copies are recycled when superseded. */
    private val pendingEvent = AtomicReference<AccessibilityEvent?>(null)

    /** Dedupe identical consecutive USSD screen reports for the current session. */
    private var lastReportedUssdScreen: String? = null

    companion object {
        /** Packages that draw the USSD/MMI dialog. Dialers and SystemUI are intentionally excluded. */
        val USSD_DIALOG_PACKAGES = setOf(
            "com.android.phone",
            "com.transsion.smartcaller",
            "com.sh.smart.caller",
        )

        private val SYSTEM_DIALOG_TEXTS = setOf(
            "Pop-up window", "Carrier info"
        )

        private val BUTTON_TEXTS = listOf("send", "ok", "close", "cancel", "back", "got it", "done")
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) return
        // Main thread: cheap filters + enqueue only.
        if (!sessionManager.isSessionActive()) return
        val pkg = event.packageName?.toString() ?: return
        if (!USSD_DIALOG_PACKAGES.contains(pkg)) return
        if (settingsRepository.processingMode.value != ProcessingMode.ADVANCED) return

        val currentDevice = currentDeviceRepository.currentDevice.value
        if (currentDevice.isMIUI || currentDevice.isXiaomi || currentDevice.isEMUI) {
            if (event.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return
        }

        val copy = obtainEventCopy(event)
        pendingEvent.getAndSet(copy)?.recycle()
        scheduleDrain()
    }

    override fun onInterrupt() {}

    override fun onServiceConnected() {
        super.onServiceConnected()
        startWorkerThread()
        serviceScope.launch {
            accessibilityRepository.notifyAccessibilityServiceConnected()
            currentDeviceRepository.detectCurrentDevice()
            sessionManager.sessionStateFlow.collect { state ->
                when (state) {
                    null,
                    is UssdSessionState.Success,
                    is UssdSessionState.Failure,
                        -> scheduleDismissAllDialogs()

                    else -> {}
                }
            }
        }
    }

    private fun startWorkerThread() {
        if (workerHandler != null) return
        val thread = HandlerThread(
            "ussd-a11y-worker",
            Process.THREAD_PRIORITY_DEFAULT,
        ).also { it.start() }
        workerThread = thread
        workerHandler = Handler(thread.looper)
    }

    private fun scheduleDrain() {
        startWorkerThread()
        val handler = workerHandler ?: return
        // Collapse bursts: remove pending drains, then post one that takes the latest event.
        handler.removeCallbacks(drainRunnable)
        handler.post(drainRunnable)
    }

    private val drainRunnable = Runnable {
        val event = pendingEvent.getAndSet(null) ?: return@Runnable
        try {
            handleAccessibilityEvent(event)
        } finally {
            event.recycle()
        }
    }

    private fun scheduleDismissAllDialogs() {
        startWorkerThread()
        workerHandler?.post { dismissAllDialogs() }
    }

    private fun handleAccessibilityEvent(event: AccessibilityEvent) {
        // Drain path must re-check: stale/superseded events must never process foreign packages.
        if (!isAllowedUssdPackage(event.packageName)) return
        if (!isUSSDWidget(event)) return

        val hasInputField = hasInputField(event)

        if (hasInputField) {
            if (offerSession.isActive()) {
                val screenText = collectAllTexts(event).joinToString("\n")
                maybeReportUssdScreen(screenText)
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
                                    null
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
            maybeReportUssdScreen(finalResponse)
            clickFinalDialogButton(event)
            if (offerSession.isDryRun()) {
                completeSessionAfterSteps(finalResponse)
            } else {
                completeSession(finalResponse)
            }
        }
    }

    private fun maybeReportUssdScreen(screenText: String) {
        if (offerSession.isDryRun()) return
        val trimmed = screenText.trim()
        if (trimmed.isBlank()) return
        if (trimmed == lastReportedUssdScreen) return
        val transaction = sessionManager.getCurrentTransaction() ?: return
        if (transaction.remoteTransactionId == null) return

        lastReportedUssdScreen = trimmed
        serviceScope.launch(Dispatchers.IO) {
            reportProgress.reportUssdScreen(transaction, trimmed)
        }
    }

    private fun obtainEventCopy(event: AccessibilityEvent): AccessibilityEvent {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            AccessibilityEvent(event)
        } else {
            @Suppress("DEPRECATION")
            AccessibilityEvent.obtain(event)
        }
    }

    private fun resolveStepInput(step: OfferStep): String? {
        return when (step.inputMode) {
            InputMode.STATIC -> step.inputValue
            InputMode.DYNAMIC -> {
                val transaction = sessionManager.getCurrentTransaction() ?: return null
                val dialInputs = dialInputsStore.get(transaction.id)
                step.resolveInputValue(
                    phoneNumber = dialInputs?.phone,
                    amount = dialInputs?.amount?.toString(),
                )
            }

            null -> null
        }
    }

    private fun isAllowedUssdPackage(packageName: CharSequence?): Boolean {
        val pkg = packageName?.toString() ?: return false
        return USSD_DIALOG_PACKAGES.contains(pkg)
    }

    /**
     * [rootInActiveWindow] can be WhatsApp (or any FG app) even when the triggering
     * event briefly matched a phone package. Only return a root from the USSD allowlist.
     */
    private fun ussdRootInActiveWindow(): AccessibilityNodeInfo? {
        val root = rootInActiveWindow ?: return null
        if (!isAllowedUssdPackage(root.packageName)) return null
        return root
    }

    /**
     * Prefer [AccessibilityEvent.source] when it belongs to an allowed USSD package;
     * otherwise fall back to an allowlisted active-window root (never a foreign app).
     */
    private fun resolveUssdTreeRoot(event: AccessibilityEvent): AccessibilityNodeInfo? {
        val source = event.source
        if (source != null && isAllowedUssdPackage(source.packageName)) {
            return source
        }
        return ussdRootInActiveWindow()
    }

    private fun collectAllTexts(event: AccessibilityEvent): List<String> {
        // Event text is only trusted when the event itself is from an allowlisted package.
        val eventTexts = if (isAllowedUssdPackage(event.packageName)) {
            event.text.map { it.toString().trim() }.filter { it.isNotEmpty() }
        } else {
            emptyList()
        }

        val rootNode = ussdRootInActiveWindow()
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
        // Never treat foreign-app chrome (e.g. WhatsApp Send/Back) as a USSD dialog.
        if (!isAllowedUssdPackage(event.packageName)) return false

        // Strong MMI signal: editable input on an allowlisted package.
        if (hasInputField(event)) return true

        // Final/info USSD dialogs: button labels only count when collected from allowlisted trees.
        val allTexts = collectAllTexts(event)
        if (allTexts.isEmpty()) return false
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
        // Never click Send/Back/etc. in WhatsApp or other FG apps.
        val rootNode = ussdRootInActiveWindow() ?: return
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
        val root = resolveUssdTreeRoot(event) ?: return nodes
        extractNodes(nodes, root)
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

    private fun completeSessionAfterSteps(finalResponse: String) {
        dismissAllDialogs()
        if (offerSession.isDryRun()) {
            sessionManager.completeSession(UssdSessionState.Success(finalResponse))
            return
        }
        completeSession(finalResponse)
    }

    private fun completeSession(finalResponse: String) {
        dismissAllDialogs()

        val offerCode = resolveCurrentOfferCode()
        if (classifyUssdSuccess.isSuccessful(finalResponse, offerCode)) {
            sessionManager.completeSession(UssdSessionState.Success(finalResponse))
        } else {
            sessionManager.completeSession(UssdSessionState.Failure(finalResponse))
        }
    }

    private fun resolveCurrentOfferCode(): String? =
        sessionManager.getCurrentTransaction()?.offer?.code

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
        workerHandler?.removeCallbacksAndMessages(null)
        pendingEvent.getAndSet(null)?.recycle()
        workerThread?.quitSafely()
        workerHandler = null
        workerThread = null
        serviceScope.launch {
            accessibilityRepository.postAccessibilityServiceStatus(false)
        }
        serviceJob.cancel()
        super.onDestroy()
    }
}
