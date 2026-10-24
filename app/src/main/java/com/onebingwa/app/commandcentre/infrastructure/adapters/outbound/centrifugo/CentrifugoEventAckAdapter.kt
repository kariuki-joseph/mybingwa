package com.onebingwa.app.commandcentre.infrastructure.adapters.outbound.centrifugo

import com.onebingwa.app.centrifugo.infrastructure.adapter.ClientAdapter
import com.onebingwa.app.commandcentre.application.ports.outbound.EventAckPort
import com.onebingwa.app.commandcentre.domain.model.EventId
import dagger.Lazy
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CentrifugoEventAckAdapter @Inject constructor(
    private val clientAdapter: Lazy<ClientAdapter>,
) : EventAckPort {
    override suspend fun ack(id: EventId) {
        clientAdapter.get().ackEvent(id.value)
    }
}
