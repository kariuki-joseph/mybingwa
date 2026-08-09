package com.onebingwa.app.centrifugo.domain.handler

import com.onebingwa.app.centrifugo.domain.model.CommandContext

interface CommandHandler {
    suspend fun canHandle(context: CommandContext): Boolean
    suspend fun handle(context: CommandContext)
}
