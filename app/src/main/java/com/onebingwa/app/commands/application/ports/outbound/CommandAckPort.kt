package com.onebingwa.app.commands.application.ports.outbound

import com.onebingwa.app.commands.domain.model.CommandId

interface CommandAckPort {
    suspend fun ack(commandId: CommandId)
}
