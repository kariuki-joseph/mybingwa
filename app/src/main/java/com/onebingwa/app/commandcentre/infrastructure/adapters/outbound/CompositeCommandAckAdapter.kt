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
            centrifugo.ack(commandId)
            return
        } catch (e: CancellationException) {
            throw e
        } catch (e: Throwable) {
            // centrifuge-java ReplyError extends Throwable, not Exception.
            Log.w(TAG, "Centrifugo RPC failed for command_id=$commandId; trying HTTP ack", e)
        }

        http.ack(commandId)
    }
}
