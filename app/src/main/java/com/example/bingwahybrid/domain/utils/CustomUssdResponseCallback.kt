package com.example.bingwahybrid.domain.utils

import android.annotation.SuppressLint
import android.telephony.TelephonyManager

@SuppressLint("NewApi")
class CustomUssdResponseCallback(
    private val transactionId: String,
    private val onSuccess: (transactionId: String, response: String) -> Unit,
    private val onFailure: (transactionId: String, failureCode: Int, response: String) -> Unit
) : TelephonyManager.UssdResponseCallback() {

    companion object {
        private val FAILURE_REGEX = Regex(
            "(?i)\\b(error|failed|not available|invalid|denied|unavailable|unsupported|try again|does not exist|timeout)\\b"
        )
    }

    override fun onReceiveUssdResponse(telephonyManager: TelephonyManager, request: String, response: CharSequence) {
        val responseText = response.toString()
        if (FAILURE_REGEX.containsMatchIn(responseText)) {
            onFailure(transactionId, -1, responseText)
        } else {
            onSuccess(transactionId, responseText)
        }
    }

    override fun onReceiveUssdResponseFailed(telephonyManager: TelephonyManager, request: String, failureCode: Int) {
        onFailure(transactionId, failureCode, "USSD request failed with code $failureCode")
    }
}