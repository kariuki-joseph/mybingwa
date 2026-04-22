package com.example.bingwahybrid.domain.sms.processor

import com.example.bingwahybrid.domain.sms.handler.PrioritizedSmsHandler
import com.example.bingwahybrid.domain.sms.model.SmsContext
import javax.inject.Inject

class SmsProcessor @Inject constructor(
    handlers: Set<@JvmSuppressWildcards PrioritizedSmsHandler>
) {
    private val orderedHandlers = handlers.sortedByDescending { it.priority }

    suspend fun processMessage(
        message: String,
        sender: String,
        simSlot: Int
    ) {
        val context = SmsContext(
            message = message,
            sender = sender,
            simSlot = simSlot
        )

        orderedHandlers
            .firstOrNull { it.canHandle(context) }
            ?.handle(context)
    }
}