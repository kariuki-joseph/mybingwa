package com.onebingwa.app.transactions.engine.utils

import android.annotation.SuppressLint
import android.telephony.TelephonyManager
import com.onebingwa.app.domain.enums.TransactionType
import com.onebingwa.app.successpatterns.application.ports.inbound.ClassifyUssdSuccess
import com.onebingwa.app.transactions.domain.model.Transaction

@SuppressLint("NewApi")
class CustomUssdResponseCallback(
    private val transaction: Transaction,
    private val offerCode: String? = null,
    private val classifyUssdSuccess: ClassifyUssdSuccess,
    private val onSuccess: (transaction: Transaction, response: String) -> Unit,
    private val onFailure: (transaction: Transaction, failureCode: Int, response: String) -> Unit,
) : TelephonyManager.UssdResponseCallback() {
    override fun onReceiveUssdResponse(
        telephonyManager: TelephonyManager,
        request: String,
        response: CharSequence?,
    ) {
        val responseText = response?.toString() ?: ""
        val patternOfferCode =
            if (transaction.type == TransactionType.AIRTIME_BALANCE_CHECK) null else offerCode
        if (responseText.isNotEmpty() &&
            classifyUssdSuccess.isSuccessful(responseText, patternOfferCode)
        ) {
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
