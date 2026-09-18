package com.onebingwa.app.commands.infrastructure.adapters.outbound

import android.util.Log
import com.onebingwa.app.commands.application.ports.outbound.CommandAckPort
import com.onebingwa.app.commands.domain.model.CommandId
import com.onebingwa.app.commands.infrastructure.adapters.outbound.centrifugo.CentrifugoCommandAckAdapter
import com.onebingwa.app.commands.infrastructure.adapters.outbound.http.HttpCommandAckAdapter
import javax.inject.Inject
import javax.inject.Singleton

private const val TAG = "CompositeCommandAck"

@Singleton
class CompositeCommandAckAdapter @Inject constructor(
    private val http: HttpCommandAckAdapter,
    private val centrifugo: CentrifugoCommandAckAdapter,
) : CommandAckPort {
    override suspend fun ack(commandId: CommandId) {
        try {
            http.ack(commandId)
        } catch (e: Exception) {
            Log.w(TAG, "HTTP ack failed for command_id=$commandId; trying Centrifugo RPC", e)
            centrifugo.ack(commandId)
        }
    }
}
