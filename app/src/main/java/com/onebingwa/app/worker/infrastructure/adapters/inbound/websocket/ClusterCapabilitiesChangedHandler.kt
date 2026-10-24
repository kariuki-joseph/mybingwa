package com.onebingwa.app.worker.infrastructure.adapters.inbound.websocket

import com.onebingwa.app.commandcentre.domain.handler.PrioritizedEventHandler
import com.onebingwa.app.commandcentre.domain.model.DeviceEvent
import com.onebingwa.app.commandcentre.domain.model.EventType
import com.onebingwa.app.worker.application.service.ClusterCapabilitiesReconciler
import javax.inject.Inject

class ClusterCapabilitiesChangedHandler @Inject constructor(
    private val reconciler: ClusterCapabilitiesReconciler,
) : PrioritizedEventHandler {
    override val priority: Int = 80
    override val eventType: EventType = EventType.create(EVENT)

    override suspend fun handle(event: DeviceEvent) {
        val clusterId = event.payload["clusterId"] as? String
        reconciler.execute(clusterId?.trim()?.takeIf { it.isNotEmpty() })
    }

    companion object {
        const val EVENT = "ClusterCapabilitiesChanged"
    }
}
