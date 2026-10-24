package com.onebingwa.app.commandcentre.infrastructure.adapters.outbound.centrifugo

import com.onebingwa.app.centrifugo.infrastructure.adapter.ClientAdapter
import com.onebingwa.app.commandcentre.application.ports.outbound.CommandAckPort
import com.onebingwa.app.commandcentre.domain.model.CommandId
import dagger.Lazy
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CentrifugoCommandAckAdapter @Inject constructor(
    private val clientAdapter: Lazy<ClientAdapter>,
) : CommandAckPort {
    override suspend fun ack(commandId: CommandId) {
        clientAdapter.get().ackCommand(commandId.value)
    }
}
