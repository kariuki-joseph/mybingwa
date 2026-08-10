package com.onebingwa.app.centrifugo.infrastructure.adapter.command

import android.util.Log
import com.onebingwa.app.centrifugo.domain.handler.PrioritizedCommandHandler
import com.onebingwa.app.centrifugo.domain.model.CommandContext
import com.onebingwa.app.centrifugo.domain.model.Commands
import com.onebingwa.app.successpatterns.domain.port.inbound.SuccessPatternsPort
import javax.inject.Inject

private const val TAG = "Centrifugo.SuccessPatternsSync"

/**
 * Payload: { "command": "success_patterns.sync", "data": { "version": 4 } }
 * data is optional; always re-fetches and force-applies the REST sync document.
 */
class SuccessPatternsSyncCommandHandler @Inject constructor(
    private val successPatternsPort: SuccessPatternsPort,
) : PrioritizedCommandHandler {
    override val priority: Int = 90

    override suspend fun canHandle(context: CommandContext): Boolean {
        return context.command.equals(Commands.SUCCESS_PATTERNS_SYNC, ignoreCase = true)
    }

    override suspend fun handle(context: CommandContext) {
        val hintedVersion = context.data.intOrNull(CommandDataKeys.VERSION)
        Log.i(
            TAG,
            "Syncing success patterns (hintedVersion=$hintedVersion local=${successPatternsPort.localVersion()})",
        )
        try {
            // Force apply so REST UUID id / content changes always win after a push.
            successPatternsPort.sync(force = true)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to sync success patterns", e)
        }
    }
}
