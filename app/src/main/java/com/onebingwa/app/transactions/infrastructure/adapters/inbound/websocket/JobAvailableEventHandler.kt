package com.onebingwa.app.transactions.infrastructure.adapters.inbound.websocket

import android.util.Log
import com.onebingwa.app.commandcentre.domain.handler.PrioritizedEventHandler
import com.onebingwa.app.commandcentre.domain.model.DeviceEvent
import com.onebingwa.app.commandcentre.domain.model.EventType
import com.onebingwa.app.transactions.application.service.FetchAssignedJobs
import javax.inject.Inject

private const val TAG = "JobAvailable"

class JobAvailableEventHandler @Inject constructor(
    private val fetchAssignedJobs: FetchAssignedJobs,
) : PrioritizedEventHandler {
    override val priority: Int = 100
    override val eventType: EventType = EventType.create(EVENT)

    override suspend fun handle(event: DeviceEvent) {
        Log.i(TAG, "JobAvailable id=${event.id}")
        fetchAssignedJobs.execute()
    }

    companion object {
        const val EVENT = "JobAvailable"
    }
}
