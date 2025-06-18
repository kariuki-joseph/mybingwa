package com.example.bingwahybrid.domain.services

import android.accessibilityservice.AccessibilityService
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import android.util.Log
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import com.example.bingwahybrid.domain.enums.ProcessingMode
import com.example.bingwahybrid.domain.enums.UssdSessionState
import com.example.bingwahybrid.domain.repository.AccessibilityRepository
import com.example.bingwahybrid.domain.repository.SettingsRepository
import com.example.bingwahybrid.domain.repository.UssdSessionManager
import com.example.bingwahybrid.domain.repository.UssdStepsRepository
import com.example.bingwahybrid.domain.utils.UssdUtils
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale
import javax.inject.Inject

private const val TAG = "UssdAccessibilityService"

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

    private val serviceJob = Job()
    private val serviceScope = CoroutineScope(Dispatchers.Main + serviceJob)

    private var ussdTimeoutJob: Job? = null

    companion object {
        private const val SESSION_TIMEOUT = 10000L
        private val BUTTON_TEXTS = listOf("send", "ok", "close", "cancel", "back","got it", "done")
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (settingsRepository.processingMode.value != ProcessingMode.ADVANCED) return
        if (!sessionManager.isSessionActive()) return
        if (event == null) {
            return
        }

        if (isUSSDWidget(event)) {
            val hasInputField = hasInputField(event)

            if (hasInputField) {
                if (ussdStepsRepository.isEmpty()) {
                    val response = getFinalResponse(event)
                    dismissDialog(event)
                    completeSession(response)
                } else {
                    val currentStep = ussdStepsRepository.pollStep()!!
                    enterText(event, currentStep)
                    clickButton(event, "SEND") // "Send" for session proceeding smoothly
                    startTimeoutWatcher()
                }
                return
            }

            if (isFinalDialog(event)) {
                val finalResponse = getFinalResponse(event)
                clickFinalDialogButton(event)
                completeSession(finalResponse)
                return
            }
        }
    }

    override fun onInterrupt() {}

    private fun isUSSDWidget(event: AccessibilityEvent): Boolean {
        // Try to get text from the event itself first
        val eventTexts = event.text.map { it.toString().trim() }.filter { it.isNotEmpty() }
        
        // Also try to get text from the current root window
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
        
        // Get text from event source nodes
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
        
        // Combine all text sources
        val allTexts = (eventTexts + rootTexts + nodeTexts).filter { it.isNotEmpty() }.distinct()
        
        // Check if any of the button texts are present in the dialog
        return allTexts.any { text ->
            val lowerText = text.lowercase(Locale.getDefault())
            BUTTON_TEXTS.any { buttonText -> lowerText.contains(buttonText) }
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
                    val clipboardManager =
                        getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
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

    private fun dismissDialog(event: AccessibilityEvent) {
        val nodes = getNodes(event)
        nodes.asSequence()
            .filter { isButton(it) }
            .filter { button ->
                BUTTON_TEXTS.any { text ->
                    button.text?.toString()?.lowercase(Locale.getDefault())?.contains(text) == true
                }
            }
            .forEach { button ->
                button.performAction(AccessibilityNodeInfo.ACTION_CLICK)
            }
    }

    private fun dismissCurrentDialog() {
        val rootNode = rootInActiveWindow ?: return
        val nodes = mutableListOf<AccessibilityNodeInfo>()
        extractNodes(nodes, rootNode)

        nodes
            .asSequence()
            .filter { isButton(it) }
            .filter { button ->
                BUTTON_TEXTS.any { text ->
                    button.text?.toString()?.lowercase(Locale.getDefault())?.contains(text) == true
                }
            }
            .forEach { button ->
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
        // Try to get text from the event itself first
        val eventTexts = event.text.map { it.toString().trim() }.filter { it.isNotEmpty() }

        // Also try to get text from the current root window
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

        // Get text from event source nodes
        val nodes = getNodes(event)
//        Log.d(TAG, "Total nodes found: ${nodes.size}")
        
        // Collect all text content from all nodes including different text properties
        val allTexts = mutableListOf<String>()
        
        nodes.forEachIndexed { index, node ->
            val nodeText = node.text?.toString()?.trim()
            val contentDesc = node.contentDescription?.toString()?.trim()
            val hint = node.hintText?.toString()?.trim()
            
            if (!nodeText.isNullOrEmpty()) {
                allTexts.add(nodeText)
            }
            if (!contentDesc.isNullOrEmpty()) {
                allTexts.add(contentDesc)
            }
            if (!hint.isNullOrEmpty()) {
                allTexts.add(hint)
            }
            
            // Log node details for debugging
//            Log.d(TAG, "Node $index - className: ${node.className}, isClickable: ${node.isClickable}, isEditable: ${node.isEditable}")
        }
        
        // Combine all text sources
        val combinedTexts = (eventTexts + rootTexts + allTexts).filter { it.isNotEmpty() }.distinct()

        // Filter out button texts and get the main response content
        val responseTexts = combinedTexts.filter { text ->
            val lowerText = text.lowercase(Locale.getDefault())
            !BUTTON_TEXTS.any { buttonText -> lowerText.contains(buttonText) }
        }

        // Join all response texts with spaces to create a complete response
        val finalResponse = responseTexts.joinToString(" ").trim()
        
        return finalResponse
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        serviceScope.launch {
            accessibilityRepository.notifyAccessibilityServiceConnected()
        }
    }

    private fun completeSession(finalResponse: String) {
        ussdTimeoutJob?.cancel()
        dismissCurrentDialog()
        if (UssdUtils.isSuccessfulResponse(finalResponse)) {
            sessionManager.completeSession(UssdSessionState.Success(finalResponse))
        } else {
            sessionManager.completeSession(UssdSessionState.Failure(finalResponse))
        }
    }

    private fun startTimeoutWatcher() {
        ussdTimeoutJob?.cancel()
        ussdTimeoutJob = CoroutineScope(Dispatchers.IO).launch {
            delay(SESSION_TIMEOUT)
            dismissCurrentDialog()
            sessionManager.completeSession(UssdSessionState.Failure("Ussd Session Timed Out!"))
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        serviceScope.launch {
            accessibilityRepository.postAccessibilityServiceStatus(false)
            serviceJob.cancel()
        }
    }
}