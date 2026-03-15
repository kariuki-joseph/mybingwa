package com.example.bingwahybrid.domain.engine.utils

import android.annotation.SuppressLint
import android.telephony.TelephonyManager
import com.example.bingwahybrid.domain.model.Transaction
import com.example.bingwahybrid.domain.engine.utils.UssdUtils

@SuppressLint("NewApi")
class CustomUssdResponseCallback(
    private val transaction: Transaction,
    private val onSuccess: (transaction: Transaction, response: String) -> Unit,
    private val onFailure: (transaction: Transaction, failureCode: Int, response: String) -> Unit,
) : TelephonyManager.UssdResponseCallback() {
    override fun onReceiveUssdResponse(
        telephonyManager: TelephonyManager,
        request: String,
        response: CharSequence?,
    ) {
        val responseText = response?.toString() ?: ""
        if (responseText.isNotEmpty() && UssdUtils.Companion.isSuccessfulResponse(responseText)) {
            onSuccess(transaction, responseText)
        } else {
            onFailure(transaction, -1, responseText.ifEmpty { "No response received" })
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