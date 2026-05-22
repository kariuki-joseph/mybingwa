package com.example.bingwahybrid.domain.sms.dispatcher

import com.example.bingwahybrid.domain.sms.handler.PrioritizedSmsHandler
import com.example.bingwahybrid.domain.sms.model.SmsContext
import javax.inject.Inject

class SmsDispatcher @Inject constructor(
    handlers: Set<@JvmSuppressWildcards PrioritizedSmsHandler>
) {
    private val orderedHandlers = handlers.sortedByDescending { it.priority }

    suspend fun dispatch(context: SmsContext) {
        orderedHandlers.firstOrNull { it.canHandle(context) }?.handle(context)
    }
}