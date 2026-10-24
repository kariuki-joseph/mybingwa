package com.onebingwa.app.commandcentre.domain.handler

import com.onebingwa.app.commandcentre.domain.model.DeviceEvent
import com.onebingwa.app.commandcentre.domain.model.EventType

interface PrioritizedEventHandler {
    val priority: Int
    val eventType: EventType
    suspend fun handle(event: DeviceEvent)

    fun matches(event: DeviceEvent): Boolean = eventType.matches(event.type)
}
