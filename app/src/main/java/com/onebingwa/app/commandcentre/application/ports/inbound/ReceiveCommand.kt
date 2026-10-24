package com.onebingwa.app.commandcentre.application.ports.inbound

import com.onebingwa.app.commandcentre.domain.model.Command

interface ReceiveCommand {
    suspend fun execute(command: Command)
}