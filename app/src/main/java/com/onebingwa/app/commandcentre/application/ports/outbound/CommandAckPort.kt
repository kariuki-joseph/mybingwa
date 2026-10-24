package com.onebingwa.app.commandcentre.application.ports.outbound

import com.onebingwa.app.commandcentre.domain.model.CommandId

interface CommandAckPort {
    suspend fun ack(commandId: CommandId)
}