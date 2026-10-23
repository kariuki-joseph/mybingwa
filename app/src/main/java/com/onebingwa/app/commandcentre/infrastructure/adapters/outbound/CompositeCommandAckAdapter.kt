package com.onebingwa.app.commandcentre.infrastructure.adapters.outbound

import android.util.Log
import com.onebingwa.app.commandcentre.application.ports.outbound.CommandAckPort
import com.onebingwa.app.commandcentre.domain.model.CommandId
import com.onebingwa.app.commandcentre.infrastructure.adapters.outbound.centrifugo.CentrifugoCommandAckAdapter
import com.onebingwa.app.commandcentre.infrastructure.adapters.outbound.http.HttpCommandAckAdapter
import kotlinx.coroutines.CancellationException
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
            return
        } catch (e: CancellationException) {
            throw e
        } catch (e: Throwable) {
            Log.w(TAG, "HTTP ack failed for command_id=$commandId; trying Centrifugo RPC", e)
        }

        centrifugo.ack(commandId)
    }
}
