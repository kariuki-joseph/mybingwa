package com.example.bingwahybrid.domain.utils

import android.annotation.SuppressLint
import android.telephony.TelephonyManager
import android.util.Log

private const val TAG = "CustomUssdResponseCallback"

@SuppressLint("NewApi")
class CustomUssdResponseCallback(
    private val transactionId: String,
    private val onSuccess: (transactionId: String, response: String) -> Unit,
    private val onFailure: (transactionId: String, failureCode: Int, response: String) -> Unit,
) : TelephonyManager.UssdResponseCallback() {

    companion object {
        val FAILURE_REGEX = Regex(
            "(?i)\\b(sorry|error|failed|fail|not available|invalid|denied|unavailable|unsupported|try again|does not exist|timeout|not recognized|insufficient|blocked|restricted|forbidden|service not reachable|balance too low|expired|network problem|cancelled|connection problem|terminated|invalid input|unregistered|unsuccessful|Max Number of Menu Retries)\\b"
        )
    }

    override fun onReceiveUssdResponse(
        telephonyManager: TelephonyManager,
        request: String,
        response: CharSequence,
    ) {
        val responseText = response.toString()
        Log.d(TAG, responseText)
        if (FAILURE_REGEX.containsMatchIn(responseText)) {
            Log.d(TAG, "Failed ussd response: $responseText")
            onFailure(transactionId, -1, responseText)
        } else {
            Log.d(TAG, "Successful ussd response: $responseText")
            onSuccess(transactionId, responseText)
        }
    }

    override fun onReceiveUssdResponseFailed(
        telephonyManager: TelephonyManager,
        request: String,
        failureCode: Int,
    ) {
        onFailure(transactionId, failureCode, "USSD request failed with code $failureCode")
    }
}