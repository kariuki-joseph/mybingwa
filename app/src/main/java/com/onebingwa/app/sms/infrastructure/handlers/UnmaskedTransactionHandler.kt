package com.onebingwa.app.sms.infrastructure.handlers

import android.util.Log
import com.onebingwa.app.sms.domain.handler.PrioritizedSmsHandler
import com.onebingwa.app.sms.domain.messageextractor.MessageExtractor
import com.onebingwa.app.sms.domain.model.SmsContext
import com.onebingwa.app.sms.domain.model.SmsSender
import javax.inject.Inject
import javax.inject.Named

private const val TAG = "UnmaskedTransactionHandler"

/**
 * Legacy unmask flow depended on Transaction.customer / mpesaCode.
 * Those fields were removed — this handler is a no-op until the server-driven flow replaces it.
 */
class UnmaskedTransactionHandler @Inject constructor(
    @Named("unmaskedTransactionMessageExtractor")
    private val messageExtractor: MessageExtractor,
) : PrioritizedSmsHandler {
    override val priority: Int = 30

    override suspend fun canHandle(context: SmsContext): Boolean {
        val regex = Regex(
            "Your request for M-PESA Transaction ID ([A-Z0-9]+) has been approved\\.?",
            RegexOption.IGNORE_CASE,
        )
        if (!regex.containsMatchIn(context.message)) return false
        if (context.sender != SmsSender.SAFARICOM_334) return false
        return true
    }

    override suspend fun handle(context: SmsContext) {
        messageExtractor.extractDetails(context.message)
        Log.i(TAG, "Ignoring unmask SMS: transactions no longer carry customer/mpesa identity")
    }
}
