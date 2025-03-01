package com.example.bingwahybrid.domain.utils

import android.annotation.SuppressLint
import android.telephony.TelephonyManager
import com.example.bingwahybrid.domain.model.Transaction

@SuppressLint("NewApi")
class CustomUssdResponseCallback(
    private val transaction: Transaction,
    private val onSuccess: (transaction: Transaction, response: String) -> Unit,
    private val onFailure: (transaction: Transaction, failureCode: Int, response: String) -> Unit,
) : TelephonyManager.UssdResponseCallback() {

    companion object {
        private val SUCCESS_REGEX = Regex(
            "(?i)\\b(Kindly wait as we process your request|Kindly wait while we process your request|You have successfully purchased|You have transferred \\d+\\.\\d{2} KSH from your account to|Airtime Bal).*"
        )
    }

    override fun onReceiveUssdResponse(
        telephonyManager: TelephonyManager,
        request: String,
        response: CharSequence,
    ) {
        val responseText = response.toString()
        if (SUCCESS_REGEX.containsMatchIn(responseText)) {
            onSuccess(transaction, responseText)
        } else {
            onFailure(transaction, -1, responseText)
        }
    }

    override fun onReceiveUssdResponseFailed(
        telephonyManager: TelephonyManager,
        request: String,
        failureCode: Int,
    ) {
        onFailure(transaction, failureCode, "Connection problem or invalid MMI code")
    }
}