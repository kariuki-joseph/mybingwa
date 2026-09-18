package com.onebingwa.app.commands.application.service

import android.util.Log
import com.onebingwa.app.commands.domain.handler.PrioritizedCommandHandler
import com.onebingwa.app.commands.domain.model.CommandContext
import javax.inject.Inject
import javax.inject.Singleton

private const val TAG = "CommandDispatcher"

@Singleton
class CommandDispatcher @Inject constructor(
    handlers: Set<@JvmSuppressWildcards PrioritizedCommandHandler>,
) {
    private val orderedHandlers = handlers.sortedByDescending { it.priority }

    suspend fun findHandler(context: CommandContext): PrioritizedCommandHandler? {
        for (handler in orderedHandlers) {
            if (handler.canHandle(context)) return handler
        }
        return null
    }

    suspend fun dispatch(context: CommandContext) {
        val handler = findHandler(context)
        if (handler != null) {
            handler.handle(context)
            return
        }
        Log.w(TAG, "No handler for command=${context.command}")
    }
}
