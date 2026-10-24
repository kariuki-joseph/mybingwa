package com.onebingwa.app.commandcentre.application.ports.inbound

import com.onebingwa.app.commandcentre.domain.model.DeviceEvent

interface ReceiveEvent {
    suspend fun execute(event: DeviceEvent)
}
