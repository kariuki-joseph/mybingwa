package com.onebingwa.app.transactions.engine.advanced

import android.accessibilityservice.AccessibilityService
import android.annotation.SuppressLint
import android.content.ClipData
import android.content.ClipboardManager
import android.graphics.Rect
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.HandlerThread
import android.os.Process
import android.util.Log
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import com.onebingwa.app.devices.domain.registry.repository.CurrentDeviceRepository
import com.onebingwa.app.domain.enums.ProcessingMode
import com.onebingwa.app.domain.enums.TransactionType
import com.onebingwa.app.offers.domain.enums.InputKey
import com.onebingwa.app.offers.domain.enums.InputMode
import com.onebingwa.app.offers.domain.enums.StepType
import com.onebingwa.app.offers.domain.model.OfferStep
import com.onebingwa.app.settings.domain.repository.AccessibilitySettingsRepository
import com.onebingwa.app.settings.domain.repository.SettingsRepository
import com.onebingwa.app.successpatterns.application.ports.inbound.ClassifyUssdSuccess
import com.onebingwa.app.transactions.application.ports.outbound.ActiveJobLeasePort
import com.onebingwa.app.transactions.application.service.ReportTransactionProgress
import com.onebingwa.app.transactions.ussd.domain.enums.OfferStepState

import com.onebingwa.app.transactions.ussd.domain.enums.StepAction
import com.onebingwa.app.transactions.ussd.domain.enums.UssdSessionState
import com.onebingwa.app.transactions.ussd.domain.repository.OfferSession
import com.onebingwa.app.transactions.ussd.domain.repository.UssdSessionManager
import com.onebingwa.app.transactions.ussd.domain.repository.UssdStepsRepository
import com.onebingwa.app.transactions.ussd.domain.utils.OfferScanner
import com.onebingwa.app.transactions.ussd.domain.utils.UssdInvalidInput
import com.onebingwa.app.transactions.ussd.domain.utils.UssdScreenSessionMemory
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import java.util.concurrent.atomic.AtomicReference
import javax.inject.Inject

private const val TAG = "UssdAccessibility"

@SuppressLint("AccessibilityPolicy")
@AndroidEntryPoint
class UssdAccessibilityService : AccessibilityService() {
    @Inject
    lateinit var ussdStepsRepository: UssdStepsRepository

    @Inject
    lateinit var sessionManager: UssdSessionManager

    @Inject
    lateinit var accessibilitySettingsRepository: AccessibilitySettingsRepository

    @Inject
    lateinit var settingsRepository: SettingsRepository

    @Inject
    lateinit var currentDeviceRepository: CurrentDeviceRepository

    @Inject
    lateinit var offerSession: OfferSession

    @Inject
    lateinit var offerScanner: OfferScanner

    @Inject
    lateinit var classifyUssdSuccess: ClassifyUssdSuccess

    @Inject
    lateinit var reportProgress: ReportTransactionProgress

    @Inject
    lateinit var activeJobLease: ActiveJobLeasePort

    private val serviceJob = SupervisorJob()
    private val serviceScope = CoroutineScope(serviceJob + Dispatchers.Main.immediate)

    /** Dedicated worker thread for tree walks / parsing / performAction — never Main. */
    private var workerThread: HandlerThread? = null
    private var workerHandler: Handler? = null

    /** Latest pending event; older copies are recycled when superseded. */
    private val pendingEvent = AtomicReference<AccessibilityEvent?>(null)

    /** Dedupe identical consecutive USSD screen reports for the current session. */
    private var lastReportedUssdScreen: String? = null

    /** Last reply + invalid-input retry state for the current session (not input replay). */
    private val screenMemory = UssdScreenSessionMemory()

    companion object {
        /** Stock telephony USSD/MMI dialog package. OEM dialers can be added later as needed. */
        val USSD_DIALOG_PACKAGES = setOf(
            "com.android.phone",
        )
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) return
        // Main thread: cheap filters + enqueue only.
        if (!sessionManager.isSessionActive()) return
        val pkg = event.packageName?.toString() ?: return
        if (!USSD_DIALOG_PACKAGES.contains(pkg)) return
        if (settingsRepository.processingMode.value != ProcessingMode.ADVANCED) return

        val copy = obtainEventCopy(event)
        pendingEvent.getAndSet(copy)?.recycle()
        scheduleDrain()
    }

    override fun onInterrupt() {}

    override fun onServiceConnected() {
        super.onServiceConnected()
        startWorkerThread()
        serviceScope.launch {
            accessibilitySettingsRepository.notifyAccessibilityServiceConnected()
            currentDeviceRepository.detectCurrentDevice()
            sessionManager.sessionStateFlow.collect { state ->
                when (state) {
                    null,
                    is UssdSessionState.Success,
                    is UssdSessionState.Failure,
                        -> {
                        lastReportedUssdScreen = null
                        screenMemory.clear()
                        scheduleDismissAllDialogs()
                    }

                    is UssdSessionState.Processing -> {
                        lastReportedUssdScreen = null
                        screenMemory.clear()
                    }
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

        val snapshots = snapshotNodes(event)
        val hasInputField = UssdDialogNodes.selectReplyInputIndex(snapshots) != null
        val rawFingerprint = UssdDialogNodes.messageFingerprint(snapshots)
        val screenFingerprint = UssdInvalidInput.canonicalFingerprint(rawFingerprint)
            .ifBlank { rawFingerprint }

        if (hasInputField) {
            if (offerSession.isActive()) {
                handleOfferInputScreen(event, snapshots, rawFingerprint, screenFingerprint)
            } else {
                handleStepQueueInputScreen(event, snapshots, rawFingerprint, screenFingerprint)
            }
            return
        }

        if (isFinalResponseScreen(snapshots)) {
            val finalResponse = getFinalResponse(snapshots)
            clickFinalDialogButton(event)
            if (offerSession.isDryRun()) {
                completeSessionAfterSteps(finalResponse)
            } else {
                completeSession(finalResponse)
            }
        }
    }

    private fun handleOfferInputScreen(
        event: AccessibilityEvent,
        snapshots: List<UssdA11yNode>,
        rawFingerprint: String,
        screenFingerprint: String,
    ) {
        if (!maybeReportUssdScreen(rawFingerprint)) return

        if (offerScanner.isInvalidInput(rawFingerprint)) {
            handleInvalidInputRetry(event, snapshots, rawFingerprint, screenFingerprint)
            return
        }

        var currentStep = offerSession.currentStep()

        if (currentStep == null || offerSession.isComplete()) {
            val response = getFinalResponse(snapshots)
            dismissCurrentDialog(event)
            completeSessionAfterSteps(response)
            return
        }

        if (offerSession.currentStepState() == OfferStepState.AWAITING_RESPONSE) {
            when (val decision = decideAfterAwaiting(screenFingerprint)) {
                AfterAwaiting.Hold -> return
                is AfterAwaiting.MoreLookahead -> {
                    // Pattern miss for next step but More exists — paginate without advancing.
                    if (screenMemory.isEchoOfLastSubmit(screenFingerprint, decision.index)) return
                    logScreenReply(screenFingerprint, decision.index)
                    if (!submitUssdReply(event, decision.index, screenFingerprint)) {
                        Log.w(TAG, "USSD More lookahead submit failed; waiting for next event")
                    }
                    return
                }
                AfterAwaiting.Advance -> {
                    offerSession.moveToNextStep()
                    currentStep = offerSession.currentStep()
                }
            }
        }

        if (currentStep == null || offerSession.isComplete()) {
            val response = getFinalResponse(snapshots)
            dismissCurrentDialog(event)
            completeSessionAfterSteps(response)
            return
        }

        val inputValue = resolveOfferStepInput(currentStep, screenFingerprint)
        if (inputValue != null) {
            // Same screen + same input after Send = echo; different next input = advance.
            if (screenMemory.isEchoOfLastSubmit(screenFingerprint, inputValue)) return
            if (currentStep.requiresCheckoutGate()) {
                if (!ensureCheckoutGate()) return
                offerSession.markCheckoutReached()
            }
            logScreenReply(screenFingerprint, inputValue)
            if (!submitUssdReply(event, inputValue, screenFingerprint)) {
                Log.w(TAG, "USSD reply submit failed; waiting for next event")
                return
            }
            when (offerSession.currentStepState()) {
                OfferStepState.IDLE ->
                    offerSession.setCurrentStepState(OfferStepState.AWAITING_RESPONSE)

                OfferStepState.PAGINATING,
                OfferStepState.AWAITING_RESPONSE,
                    -> Unit
            }
        } else {
            // Pattern miss and no More — hold pointer; wait for next page/event.
            Log.d(TAG, "USSD screen did not match current step pattern; waiting")
        }
    }

    private fun handleStepQueueInputScreen(
        event: AccessibilityEvent,
        snapshots: List<UssdA11yNode>,
        rawFingerprint: String,
        screenFingerprint: String,
    ) {
        if (ussdStepsRepository.isEmpty()) {
            val response = getFinalResponse(snapshots)
            dismissCurrentDialog(event)
            completeSession(response)
            return
        }

        if (!maybeReportUssdScreen(rawFingerprint.ifBlank { screenFingerprint })) return

        if (offerScanner.isInvalidInput(rawFingerprint)) {
            handleInvalidInputRetry(event, snapshots, rawFingerprint, screenFingerprint)
            return
        }

        // Suppress post-Send echoes of this dialog; a later visit after other screens
        // advances (lastSubmitted fingerprint differs). Offer same-screen / More lookahead
        // is handled in decideAfterAwaiting.
        if (screenMemory.isAwaitingNextPage(screenFingerprint)) return

        val currentStep = ussdStepsRepository.peekStep() ?: return
        logScreenReply(screenFingerprint, currentStep)
        if (submitUssdReply(event, currentStep, screenFingerprint)) {
            ussdStepsRepository.pollStep()
        } else {
            Log.w(TAG, "USSD reply submit failed; will retry on next event")
        }
    }

    /**
     * After a step was sent ([OfferStepState.AWAITING_RESPONSE]):
     * - **SELECT match** (TargetFound): advance unless this is a post-Send echo of that same index.
     * - **INPUT**: advance only after the dialog text changes. A null pattern does not need a
     *   menu index. Hold while the previous screen is still up.
     * - **Pattern miss + More**: [AfterAwaiting.MoreLookahead] — submit More, do **not**
     *   move the pointer.
     * - **Total miss** or echo: hold.
     * - No next step: advance into complete only when the dialog actually changed.
     */
    private fun decideAfterAwaiting(screenFingerprint: String): AfterAwaiting {
        val nextStep = offerSession.peekNextStep()
        if (nextStep == null) {
            return if (screenMemory.isAwaitingNextPage(screenFingerprint)) {
                AfterAwaiting.Hold
            } else {
                AfterAwaiting.Advance
            }
        }
        return when (nextStep.type) {
            StepType.SELECT -> {
                when (val action = offerScanner.findAction(screenFingerprint, nextStep.pattern ?: "")) {
                    is StepAction.TargetFound -> {
                        val index = action.index ?: return AfterAwaiting.Hold
                        if (isPostSendEcho(screenFingerprint, index)) {
                            AfterAwaiting.Hold
                        } else {
                            AfterAwaiting.Advance
                        }
                    }
                    is StepAction.More -> {
                        val index = action.index ?: return AfterAwaiting.Hold
                        AfterAwaiting.MoreLookahead(index)
                    }
                    else -> AfterAwaiting.Hold
                }
            }
            StepType.INPUT -> {
                if (screenMemory.isAwaitingNextPage(screenFingerprint)) {
                    AfterAwaiting.Hold
                } else if (!offerScanner.matchesInputScreen(screenFingerprint, nextStep.pattern)) {
                    AfterAwaiting.Hold
                } else {
                    val input = resolveStepInput(nextStep)
                    if (input.isNullOrBlank()) AfterAwaiting.Hold else AfterAwaiting.Advance
                }
            }
        }
    }

    private fun isPostSendEcho(screenFingerprint: String, nextInput: String): Boolean =
        screenMemory.isAwaitingNextPage(screenFingerprint) &&
            nextInput == screenMemory.lastInput()

    private sealed class AfterAwaiting {
        data object Hold : AfterAwaiting()
        data object Advance : AfterAwaiting()
        data class MoreLookahead(val index: String) : AfterAwaiting()
    }

    /**
     * Carrier rejected the last entry. Do not advance offer/step queue; resubmit the same
     * input up to [UssdInvalidInput.MAX_RETRIES], then fail the transaction.
     * Phone-number and other INPUT/SELECT steps share this path.
     */
    private fun handleInvalidInputRetry(
        event: AccessibilityEvent,
        snapshots: List<UssdA11yNode>,
        rawFingerprint: String,
        screenFingerprint: String,
    ) {
        // Same invalid dialog still showing after we just Sent — wait for the next page.
        if (screenMemory.isAwaitingNextPage(rawFingerprint)) return

        val attempt = screenMemory.beginInvalidRetry()
        if (attempt == null) {
            Log.w(TAG, "Invalid USSD input retries exhausted")
            dismissCurrentDialog(event)
            val failureResponse = getFinalResponse(snapshots).ifBlank {
                "Invalid input after ${UssdInvalidInput.MAX_RETRIES} retries"
            }
            maybeReportUssdScreen(failureResponse)
            sessionManager.completeSession(UssdSessionState.Failure(failureResponse))
            return
        }

        val retryInput = screenMemory.inputFor(screenFingerprint)
            ?: screenMemory.lastInput()
            ?: if (offerSession.isActive()) {
                offerSession.currentStep()?.let { resolveOfferStepInput(it, screenFingerprint) }
            } else {
                ussdStepsRepository.peekStep()
            }

        if (retryInput.isNullOrEmpty()) {
            Log.w(TAG, "Invalid USSD screen but no input to retry")
            completeSessionWithResponse(event, snapshots)
            return
        }

        Log.d(
            TAG,
            "Invalid USSD input; retry $attempt/${UssdInvalidInput.MAX_RETRIES}: $retryInput"
        )
        logScreenReply(rawFingerprint, retryInput)
        if (!submitUssdReply(event, retryInput, rawFingerprint, recordInSessionMap = false)) {
            Log.w(TAG, "Invalid-input retry submit failed; waiting for next event")
        }
    }

    private fun resolveOfferStepInput(currentStep: OfferStep, screenFingerprint: String): String? {
        return when (currentStep.type) {
            StepType.SELECT -> {
                val action = offerScanner.findAction(screenFingerprint, currentStep.pattern ?: "")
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
                if (!offerScanner.matchesInputScreen(screenFingerprint, currentStep.pattern)) {
                    null
                } else {
                    resolveStepInput(currentStep)?.takeIf { it.isNotBlank() }
                }
            }
        }
    }

    /**
     * Local outbox append only — does not wait on network.
     * @return false when command is REJECTED / session aborted.
     */
    private fun maybeReportUssdScreen(screenText: String): Boolean {
        if (offerSession.isDryRun()) return true
        val trimmed = screenText.trim()
        if (trimmed.isBlank()) return true
        if (trimmed == lastReportedUssdScreen) return sessionManager.isSessionActive()
        val transaction = sessionManager.getCurrentTransaction() ?: return true

        lastReportedUssdScreen = trimmed
        val stillOwned = runBlocking(Dispatchers.IO) {
            reportProgress.reportUssdScreen(transaction, trimmed)
        }
        return stillOwned && sessionManager.isSessionActive()
    }

    /**
     * Single choke point for checkout-tagged steps: flush → renew → lease margin.
     * Untagged steps never call this (no network).
     */
    private fun ensureCheckoutGate(): Boolean {
        if (offerSession.isDryRun()) return true
        val transaction = sessionManager.getCurrentTransaction() ?: return true
        val commandId = activeJobLease.leaseFor(transaction.id)?.commandId ?: return true
        val ok = runBlocking(Dispatchers.IO) {
            reportProgress.ensureCheckoutGate(
                commandId = commandId,
                renewWaitMs = com.onebingwa.app.offers.domain.model.StepTags.CHECKOUT_RENEW_WAIT_MS,
                expectedStepMs = com.onebingwa.app.offers.domain.model.StepTags.CHECKOUT_EXPECTED_STEP_MS,
                safetyMarginMs = com.onebingwa.app.offers.domain.model.StepTags.CHECKOUT_LEASE_SAFETY_MARGIN_MS,
            )
        }
        if (!ok) {
            Log.w(TAG, "Checkout gate failed; aborting before irreversible step")
        }
        return ok && sessionManager.isSessionActive()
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
            InputMode.DYNAMIC -> when (step.inputKey) {
                InputKey.BH -> sessionManager.getCurrentTransaction()?.customer?.phone
                else -> null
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
     * Prefer the allowlisted window root so the full dialog (message + EditText + buttons)
     * is visible. [AccessibilityEvent.source] alone can be a content TextView subtree
     * that omits the reply field.
     */
    private fun resolveUssdTreeRoot(event: AccessibilityEvent): AccessibilityNodeInfo? {
        ussdRootInActiveWindow()?.let { return it }
        val source = event.source
        if (source != null && isAllowedUssdPackage(source.packageName)) {
            return source
        }
        return null
    }

    private fun toSnapshot(node: AccessibilityNodeInfo): UssdA11yNode {
        val rect = Rect()
        node.getBoundsInScreen(rect)
        val bounds = if (rect.width() > 0 || rect.height() > 0) {
            intArrayOf(rect.left, rect.top, rect.right, rect.bottom)
        } else {
            null
        }
        return UssdA11yNode(
            className = node.className?.toString(),
            text = node.text?.toString(),
            contentDescription = node.contentDescription?.toString(),
            hintText = node.hintText?.toString(),
            isEditable = node.isEditable,
            isFocusable = node.isFocusable,
            isEnabled = node.isEnabled,
            isFocused = node.isFocused,
            bounds = bounds,
        )
    }

    private fun snapshotNodes(event: AccessibilityEvent): List<UssdA11yNode> =
        getNodes(event).map { toSnapshot(it) }

    private fun isUSSDWidget(event: AccessibilityEvent): Boolean {
        if (!isAllowedUssdPackage(event.packageName)) return false

        val snapshots = snapshotNodes(event)
        if (UssdDialogNodes.selectReplyInputIndex(snapshots) != null) return true

        val messageTexts = UssdDialogNodes.collectMessageTexts(snapshots)
        if (messageTexts.isEmpty() && event.text.isEmpty()) return false

        val labels = messageTexts + event.text.mapNotNull { it?.toString()?.trim() }
            .filter { it.isNotEmpty() }
        return labels.any { UssdDialogNodes.isButtonLabel(it) }
    }

    private fun isFinalDialog(snapshots: List<UssdA11yNode>): Boolean =
        snapshots.count { UssdDialogNodes.isButton(it) } == 1

    /**
     * Terminal USSD body: single OK, or OK+Cancel after all steps (no reply field).
     * Without this, two-button finals were ignored and never reported.
     */
    private fun isFinalResponseScreen(snapshots: List<UssdA11yNode>): Boolean {
        if (isFinalDialog(snapshots)) return true
        if (UssdDialogNodes.selectReplyInputIndex(snapshots) != null) return false
        if (getFinalResponse(snapshots).isBlank()) return false
        if (!snapshots.any { UssdDialogNodes.isButton(it) }) return false
        if (offerSession.isActive()) {
            if (!offerSession.isComplete()) return false
        } else if (!ussdStepsRepository.isEmpty()) {
            return false
        }
        return true
    }

    private fun logScreenReply(screenText: String, reply: String) {
        Log.d(TAG, "USSD screen:\n$screenText")
        Log.d(TAG, "USSD reply entered: $reply")
    }

    /**
     * Types [text] only into a verified USSD EditText, confirms the value landed, then Send.
     * @return false if no clear input, verification failed, or Send could not be clicked.
     */
    private fun submitUssdReply(
        event: AccessibilityEvent,
        text: String,
        messageFingerprint: String,
        recordInSessionMap: Boolean = true,
    ): Boolean {
        if (!enterTextVerified(event, text)) return false
        if (!clickButton(event, "SEND")) {
            Log.w(TAG, "USSD Send button not clicked after verified input")
            return false
        }
        if (messageFingerprint.isBlank()) return true
        if (recordInSessionMap) {
            screenMemory.remember(messageFingerprint, text)
        } else {
            screenMemory.markSubmitted(messageFingerprint, text)
        }
        return true
    }

    private fun enterTextVerified(event: AccessibilityEvent, text: String): Boolean {
        val nodes = getNodes(event)
        val snapshots = nodes.map { toSnapshot(it) }
        val index = UssdDialogNodes.selectReplyInputIndex(snapshots)
        if (index == null) {
            Log.w(TAG, "No USSD EditText reply field found; refusing to type into content")
            return false
        }

        val node = nodes[index]
        node.performAction(AccessibilityNodeInfo.ACTION_FOCUS)
        node.performAction(AccessibilityNodeInfo.ACTION_CLICK)

        if (!setNodeText(node, text)) {
            Log.w(TAG, "ACTION_SET_TEXT/PASTE failed on USSD EditText")
            return false
        }

        node.refresh()
        if (UssdDialogNodes.replyTextMatches(node.text?.toString(), text)) {
            return true
        }

        // Clear and retry once — OEMs sometimes leave stale buffer content.
        setNodeText(node, "")
        node.refresh()
        if (!setNodeText(node, text)) return false
        node.refresh()
        val matched = UssdDialogNodes.replyTextMatches(node.text?.toString(), text)
        if (!matched) {
            Log.w(
                TAG,
                "USSD EditText verification failed: expected='$text' actual='${node.text}'",
            )
        }
        return matched
    }

    private fun setNodeText(node: AccessibilityNodeInfo, text: String): Boolean {
        val arguments = Bundle().apply {
            putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, text)
        }
        if (node.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, arguments)) {
            return true
        }
        if (text.isEmpty()) return false
        val clipboardManager = getSystemService(CLIPBOARD_SERVICE) as ClipboardManager
        clipboardManager.setPrimaryClip(ClipData.newPlainText("ussd_reply", text))
        return node.performAction(AccessibilityNodeInfo.ACTION_PASTE)
    }

    private fun clickButton(event: AccessibilityEvent, action: String): Boolean {
        val nodes = getNodes(event)
        val snapshots = nodes.map { toSnapshot(it) }
        val buttons = nodes.indices.filter { UssdDialogNodes.isButton(snapshots[it]) }
        if (buttons.isEmpty()) return false

        val targetIndex = when (action) {
            "SEND" -> {
                buttons.lastOrNull { UssdDialogNodes.isPrimaryActionButton(snapshots[it]) }
                    ?: buttons.last()
            }

            "CANCEL" -> {
                if (buttons.size > 1) buttons[buttons.size - 2] else null
            }

            else -> null
        } ?: return false

        return nodes[targetIndex].performAction(AccessibilityNodeInfo.ACTION_CLICK)
    }

    private fun clickFinalDialogButton(event: AccessibilityEvent) {
        val nodes = getNodes(event)
        val button = nodes.firstOrNull { UssdDialogNodes.isButton(toSnapshot(it)) } ?: return
        button.performAction(AccessibilityNodeInfo.ACTION_CLICK)
    }

    private fun dismissCurrentDialog(event: AccessibilityEvent) {
        val nodes = getNodes(event)
        nodes.forEach { node ->
            val snap = toSnapshot(node)
            if (UssdDialogNodes.isButton(snap) && UssdDialogNodes.isButtonLabel(snap.text)) {
                node.performAction(AccessibilityNodeInfo.ACTION_CLICK)
            }
        }
    }

    private fun dismissAllDialogs() {
        val rootNode = ussdRootInActiveWindow() ?: return
        val nodes = mutableListOf<AccessibilityNodeInfo>()
        extractNodes(nodes, rootNode)

        nodes.forEach { node ->
            val snap = toSnapshot(node)
            if (UssdDialogNodes.isButton(snap) && UssdDialogNodes.isButtonLabel(snap.text)) {
                node.performAction(AccessibilityNodeInfo.ACTION_CLICK)
            }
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

    private fun getFinalResponse(snapshots: List<UssdA11yNode>): String =
        UssdDialogNodes.collectMessageTexts(snapshots).joinToString(" ").trim()

    private fun completeSessionAfterSteps(finalResponse: String) {
        dismissAllDialogs()
        if (offerSession.isDryRun()) {
            sessionManager.completeSession(UssdSessionState.Success(finalResponse))
            return
        }
        completeSession(finalResponse)
    }

    private fun completeSession(finalResponse: String) {
        if (!maybeReportUssdScreen(finalResponse)) {
            Log.w(TAG, "Final USSD screen not reported; completing session locally")
        }
        dismissAllDialogs()

        val offerCode = resolveCurrentOfferCode()
        if (classifyUssdSuccess.isSuccessful(finalResponse, offerCode)) {
            sessionManager.completeSession(UssdSessionState.Success(finalResponse))
        } else {
            sessionManager.completeSession(UssdSessionState.Failure(finalResponse))
        }
    }

    private fun resolveCurrentOfferCode(): String? {
        val current = sessionManager.getCurrentTransaction() ?: return null
        if (current.type == TransactionType.AIRTIME_BALANCE_CHECK) return null
        return current.offer?.code
    }

    private fun completeSessionWithResponse(
        event: AccessibilityEvent,
        snapshots: List<UssdA11yNode>,
    ) {
        val response = getFinalResponse(snapshots)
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
            accessibilitySettingsRepository.postAccessibilityServiceStatus(false)
        }
        serviceJob.cancel()
        super.onDestroy()
    }
}
