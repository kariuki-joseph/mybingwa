package com.onebingwa.app.successpatterns.infrastructure.adapters.inbound.websocket

import android.util.Log
import com.onebingwa.app.commandcentre.domain.handler.PrioritizedEventHandler
import com.onebingwa.app.commandcentre.domain.model.DeviceEvent
import com.onebingwa.app.commandcentre.domain.model.EventType
import com.onebingwa.app.successpatterns.application.ports.inbound.ReconcileSuccessPatterns
import javax.inject.Inject

private const val TAG = "Centrifugo.SuccessPatternsChanged"

class CentrifugoSuccessPatternsSyncHandler @Inject constructor(
    private val reconcileSuccessPatterns: ReconcileSuccessPatterns,
) : PrioritizedEventHandler {
    override val priority: Int = 90
    override val eventType: EventType = EventType.create(EVENT)

    override suspend fun handle(event: DeviceEvent) {
        Log.i(TAG, "SuccessPatternsChanged id=${event.id}")
        reconcileSuccessPatterns.execute()
    }

    companion object {
        const val EVENT = "SuccessPatternsChanged"
    }
}
