package com.onebingwa.app.commandcentre.infrastructure.adapters.outbound

import android.util.Log
import com.onebingwa.app.commandcentre.application.ports.outbound.EventAckPort
import com.onebingwa.app.commandcentre.domain.model.CommandId
import com.onebingwa.app.commandcentre.domain.model.EventId
import com.onebingwa.app.commandcentre.infrastructure.adapters.outbound.centrifugo.CentrifugoEventAckAdapter
import com.onebingwa.app.commandcentre.infrastructure.adapters.outbound.http.HttpCommandAckAdapter
import kotlinx.coroutines.CancellationException
import javax.inject.Inject
import javax.inject.Singleton

private const val TAG = "CompositeEventAck"

@Singleton
class CompositeEventAckAdapter @Inject constructor(
    private val http: HttpCommandAckAdapter,
    private val centrifugo: CentrifugoEventAckAdapter,
) : EventAckPort {
    override suspend fun ack(id: EventId) {
        try {
            centrifugo.ack(id)
            return
        } catch (e: CancellationException) {
            throw e
        } catch (e: Throwable) {
            Log.w(TAG, "Centrifugo RPC failed for id=$id; trying HTTP ack", e)
        }

        http.ack(CommandId.create(id.value))
    }
}
