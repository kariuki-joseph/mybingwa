package com.onebingwa.app.offers.infrastructure.adapters.inbound.websocket

import com.onebingwa.app.commandcentre.domain.handler.PrioritizedEventHandler
import com.onebingwa.app.commandcentre.domain.model.DeviceEvent
import com.onebingwa.app.commandcentre.domain.model.EventType
import com.onebingwa.app.offers.application.service.ClusterOffersReconciler
import javax.inject.Inject

class ClusterOffersChangedHandler @Inject constructor(
    private val reconciler: ClusterOffersReconciler,
) : PrioritizedEventHandler {
    override val priority: Int = 80
    override val eventType: EventType = EventType.create(EVENT)

    override suspend fun handle(event: DeviceEvent) {
        reconciler.execute(event.payload.stringOrNull("clusterId"))
    }

    companion object {
        const val EVENT = "ClusterOffersChanged"
    }
}

private fun Map<String, Any?>?.stringOrNull(key: String): String? {
    val value = this?.get(key) as? String ?: return null
    return value.trim().takeIf { it.isNotEmpty() }
}
