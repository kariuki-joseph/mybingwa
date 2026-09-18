package com.onebingwa.app.successpatterns.infrastructure.adapters.inbound.websocket

import android.util.Log
import com.onebingwa.app.centrifugo.domain.handler.PrioritizedCommandHandler
import com.onebingwa.app.centrifugo.domain.model.CommandContext
import com.onebingwa.app.centrifugo.domain.model.Commands
import com.onebingwa.app.centrifugo.infrastructure.adapter.command.CommandDataKeys
import com.onebingwa.app.centrifugo.infrastructure.adapter.command.intOrNull
import com.onebingwa.app.successpatterns.application.ports.inbound.RefreshSuccessPatternConfig
import javax.inject.Inject

private const val TAG = "Centrifugo.SuccessPatternsSync"

class CentrifugoSuccessPatternsSyncHandler @Inject constructor(
    private val refreshSuccessPatternConfig: RefreshSuccessPatternConfig,
) : PrioritizedCommandHandler {
    override val priority: Int = 90

    override suspend fun canHandle(context: CommandContext): Boolean =
        context.command.equals(Commands.SUCCESS_PATTERNS_SYNC, ignoreCase = true)

    override suspend fun handle(context: CommandContext) {
        val hintedVersion = context.data.intOrNull(CommandDataKeys.VERSION)
        Log.i(TAG, "Syncing success patterns (hintedVersion=$hintedVersion)")
        try {
            refreshSuccessPatternConfig.execute()
        } catch (e: Exception) {
            Log.e(TAG, "Failed to sync success patterns", e)
        }
    }
}
