package com.example.bingwahybrid.utils

import android.annotation.SuppressLint
import android.telephony.TelephonyManager
import java.util.UUID

@SuppressLint("NewApi")
class CustomUssdResponseCallback(
    private val transactionId: UUID,
    private val onSuccess: (UUID, String) -> Unit,
    private val onFailure: (UUID, Int) -> Unit
) : TelephonyManager.UssdResponseCallback() {

    override fun onReceiveUssdResponse(telephonyManager: TelephonyManager, request: String, response: CharSequence) {
        onSuccess(transactionId, response.toString())
    }

    override fun onReceiveUssdResponseFailed(telephonyManager: TelephonyManager, request: String, failureCode: Int) {
        onFailure(transactionId, failureCode)
    }
}