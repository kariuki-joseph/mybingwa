package com.onebingwa.app.centrifugo.domain.dispatcher

import android.util.Log
import com.onebingwa.app.centrifugo.domain.handler.PrioritizedCommandHandler
import com.onebingwa.app.centrifugo.domain.model.CommandContext
import javax.inject.Inject
import javax.inject.Singleton

private const val TAG = "Centrifugo.CommandDispatcher"

@Singleton
class CommandDispatcher @Inject constructor(
    handlers: Set<@JvmSuppressWildcards PrioritizedCommandHandler>,
) {
    private val orderedHandlers = handlers.sortedByDescending { it.priority }

    suspend fun dispatch(context: CommandContext) {
        for (handler in orderedHandlers) {
            if (handler.canHandle(context)) {
                Log.i(TAG, "Dispatching command=${context.command} to ${handler::class.java.simpleName}")
                handler.handle(context)
                return
            }
        }
        Log.w(TAG, "No handler for command=${context.command}")
    }
}
