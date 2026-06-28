package com.example.bingwahybrid.domain.sms.dispatcher

import android.util.Log
import com.example.bingwahybrid.domain.sms.handler.PrioritizedSmsHandler
import com.example.bingwahybrid.domain.sms.model.SmsContext
import javax.inject.Inject

private const val TAG = "SmsDispatcher"

class SmsDispatcher @Inject constructor(
    handlers: Set<@JvmSuppressWildcards PrioritizedSmsHandler>
) {
    private val orderedHandlers = handlers.sortedByDescending { it.priority }

    suspend fun dispatch(context: SmsContext) {
        for (handler in orderedHandlers) {
            val handlerName = handler::class.java.simpleName
            val accepted = handler.canHandle(context)
            Log.d(
                TAG,
                "evaluated $handlerName(priority=${handler.priority}) canHandle=$accepted " +
                    "sender=${context.sender} simSlot=${context.simSlot}",
            )
            if (accepted) {
                Log.i(TAG, "dispatching to $handlerName sender=${context.sender}")
                handler.handle(context)
                return
            }
        }

        Log.w(
            TAG,
            "no handler accepted message sender=${context.sender} simSlot=${context.simSlot} " +
                "messagePrefix=${context.message.take(80)}",
        )
    }
}