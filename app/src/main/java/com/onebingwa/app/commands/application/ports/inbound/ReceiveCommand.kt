package com.onebingwa.app.commands.application.ports.inbound

import com.onebingwa.app.commands.domain.model.Command

interface ReceiveCommand {
    suspend fun execute(command: Command)
}