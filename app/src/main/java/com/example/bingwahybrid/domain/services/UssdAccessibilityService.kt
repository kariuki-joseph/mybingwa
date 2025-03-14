package com.example.bingwahybrid.domain.services

import android.accessibilityservice.AccessibilityService
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import android.util.Log
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import android.view.inputmethod.InputMethodManager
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


    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (settingsRepository.processingMode.value != ProcessingMode.ADVANCED) return
        if (!sessionManager.isSessionActive()) return
        if (event == null || event.text.isEmpty()) return

        if (isUSSDWidget(event)) {
            Log.d(TAG, "isUssdWidget")
            hideKeyboard()
            Log.d(TAG, "The captured widget is  a ussd widget")
            Log.d(TAG, "Current ussd steps :${ussdStepsRepository.getSteps().size}")
            val hasInputField = hasInputField(event)
            Log.d(TAG, "hasInputField: $hasInputField")
            if (hasInputField && !ussdStepsRepository.isEmpty()) {
                Log.d(TAG, "The widget has input and ussd steps is not empty")
                enterText(event, ussdStepsRepository.pollStep()!!)
                CoroutineScope(Dispatchers.Main).launch {
                    clickButton(event, 3) // Click "SEND"
                }

                startTimeoutWatcher()
            }

            if(hasInputField && ussdStepsRepository.isEmpty()){
                clickButton(event, 2) // Click "CANCEL"
                clickButton(event, 3) // Click "SEND"

                completeSession("Unprocessed entity")
            }

            if (!hasInputField && !ussdStepsRepository.isEmpty()) {
                val response = getFinalResponse(event)
                clickButton(event, 1) // Dismiss dialog if no more steps
                completeSession(response)
            }

            if (!hasInputField && ussdStepsRepository.isEmpty()) {
                val finalResponse = getFinalResponse(event)
                clickButton(event, 1) // Dismiss dialog if no more steps
                completeSession(finalResponse)
            }
        } else {
            Log.d(TAG, "The captured widget is not a ussd widget")
        }

    }

    override fun onInterrupt() {

    }

    private fun isUSSDWidget(event: AccessibilityEvent): Boolean {
        return event.className in listOf(
            "android.app.AlertDialog",
            "com.android.phone.oppo.settings.LocalAlertDialog",
            "com.zte.mifavor.widget.AlertDialog",
            "color.support.v7.app.AlertDialog"
        )
    }

    private fun hasInputField(event: AccessibilityEvent): Boolean {
        return getNodes(event).any { it.className == "android.widget.EditText" }
    }

    private fun enterText(event: AccessibilityEvent, text: String) {
        val arguments = Bundle().apply {
            putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, text)
        }

        for (node in getNodes(event)) {
            if (node.className == "android.widget.EditText") {
                if (!node.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, arguments)) {
                    val clipboardManager =
                        getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    clipboardManager.setPrimaryClip(ClipData.newPlainText("text", text))
                    node.performAction(AccessibilityNodeInfo.ACTION_PASTE)
                }
            }
        }
    }

    private fun clickButton(event: AccessibilityEvent, index: Int) {
        val nodes = getNodes(event)
        if (nodes.isNotEmpty()) {
            nodes.getOrNull(index)?.performAction(AccessibilityNodeInfo.ACTION_CLICK)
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
        if (node.childCount == 0) {
            nodes.add(node)
        } else {
            for (i in 0 until node.childCount) {
                val child = node.getChild(i)
                if (child != null) {
                    extractNodes(nodes, child)
                }
            }
        }
    }

    private fun getFinalResponse(event: AccessibilityEvent): String {
        val nodes = getNodes(event)
        return if (nodes.isNotEmpty()) return nodes[0].text.toString() else ""
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        Log.d(TAG, "Accessibility service connected!")
        serviceScope.launch {
            accessibilityRepository.notifyAccessibilityServiceConnected()
        }
    }

    private fun hideKeyboard() {
        val inputMethodManager =
            getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        inputMethodManager.toggleSoftInput(InputMethodManager.HIDE_IMPLICIT_ONLY, 0)
    }


    private fun completeSession(finalResponse: String) {
        ussdTimeoutJob?.cancel()
        if (UssdUtils.isSuccessfulResponse(finalResponse)) {
            sessionManager.completeSession(UssdSessionState.Success(finalResponse))
        } else {
            sessionManager.completeSession(UssdSessionState.Failure(finalResponse))
        }
        stopSelf()
    }

    private fun startTimeoutWatcher() {
        ussdTimeoutJob?.cancel()
        ussdTimeoutJob = CoroutineScope(Dispatchers.IO).launch {
            delay(SESSION_TIMEOUT)
            sessionManager.completeSession(UssdSessionState.Failure("Ussd Session Timed Out!"))
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        serviceScope.launch {
            Log.d(TAG, "Accessibility Service being killed...")
            accessibilityRepository.postAccessibilityServiceStatus(false)
            serviceJob.cancel()
        }
    }

    companion object {
        private const val SESSION_TIMEOUT = 15000L
    }
}