package com.onebingwa.app.commandcentre.application.ports.outbound

import com.onebingwa.app.commandcentre.domain.model.EventId

interface EventAckPort {
    suspend fun ack(id: EventId)
}
