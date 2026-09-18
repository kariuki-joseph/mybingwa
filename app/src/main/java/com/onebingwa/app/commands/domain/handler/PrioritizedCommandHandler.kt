package com.onebingwa.app.commands.domain.handler

import com.onebingwa.app.commands.domain.model.AckPolicy
import com.onebingwa.app.commands.domain.model.CommandContext
import com.onebingwa.app.commands.domain.model.CommandName

interface CommandHandler {
    suspend fun canHandle(context: CommandContext): Boolean
    suspend fun handle(context: CommandContext)
}

interface PrioritizedCommandHandler : CommandHandler {
    val priority: Int
    val commandName: CommandName
    val ackPolicy: AckPolicy get() = AckPolicy.OnReceipt

    override suspend fun canHandle(context: CommandContext): Boolean =
        context.command.matches(commandName)
}