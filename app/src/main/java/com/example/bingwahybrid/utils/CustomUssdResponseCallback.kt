package com.example.bingwahybrid.utils

import android.annotation.SuppressLint
import android.telephony.TelephonyManager

@SuppressLint("NewApi")
class CustomUssdResponseCallback(
    private val transactionId: String,
    private val onSuccess: (transactionId: String, response:String) -> Unit,
    private val onFailure: (transactionId: String, failureCode: Int) -> Unit
) : TelephonyManager.UssdResponseCallback() {

    override fun onReceiveUssdResponse(telephonyManager: TelephonyManager, request: String, response: CharSequence) {
        onSuccess(transactionId, response.toString())
    }

    override fun onReceiveUssdResponseFailed(telephonyManager: TelephonyManager, request: String, failureCode: Int) {
        onFailure(transactionId, failureCode)
    }
}