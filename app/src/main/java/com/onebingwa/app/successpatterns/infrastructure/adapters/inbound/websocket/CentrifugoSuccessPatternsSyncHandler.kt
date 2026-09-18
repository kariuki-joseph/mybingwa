package com.onebingwa.app.successpatterns.infrastructure.adapters.inbound.websocket

import android.util.Log
import com.onebingwa.app.commands.domain.handler.PrioritizedCommandHandler
import com.onebingwa.app.commands.domain.model.CommandContext
import com.onebingwa.app.commands.domain.model.CommandName
import com.onebingwa.app.commands.infrastructure.intOrNull
import com.onebingwa.app.successpatterns.application.ports.inbound.RefreshSuccessPatternConfig
import javax.inject.Inject

private const val TAG = "Centrifugo.SuccessPatternsSync"

class CentrifugoSuccessPatternsSyncHandler @Inject constructor(
    private val refreshSuccessPatternConfig: RefreshSuccessPatternConfig,
) : PrioritizedCommandHandler {
    override val priority: Int = 90
    override val commandName: CommandName = CommandName.reconstitute(COMMAND)

    override suspend fun handle(context: CommandContext) {
        val hintedVersion = context.data.intOrNull(VERSION)
        Log.i(TAG, "Syncing success patterns (hintedVersion=$hintedVersion)")
        try {
            refreshSuccessPatternConfig.execute()
        } catch (e: Exception) {
            Log.e(TAG, "Failed to sync success patterns", e)
        }
    }

    companion object {
        const val COMMAND = "success_patterns.sync"
        private const val VERSION = "version"
    }
}
