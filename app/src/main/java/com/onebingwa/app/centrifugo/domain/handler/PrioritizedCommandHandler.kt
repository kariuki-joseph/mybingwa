package com.onebingwa.app.centrifugo.domain.handler

interface PrioritizedCommandHandler : CommandHandler {
    val priority: Int
}
