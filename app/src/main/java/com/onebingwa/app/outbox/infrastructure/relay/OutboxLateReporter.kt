package com.onebingwa.app.outbox.infrastructure.relay

import android.util.Log
import com.onebingwa.app.outbox.application.ports.outbound.OutboxDeliveryPort
import com.onebingwa.app.outbox.application.ports.outbound.OutboxLateReportEvent
import com.onebingwa.app.outbox.application.ports.outbound.OutboxLeaseCoordinationPort
import com.onebingwa.app.outbox.application.ports.outbound.OutboxPort
import com.onebingwa.app.outbox.domain.OutboxEventType
import javax.inject.Inject
import javax.inject.Singleton

private const val TAG = "OutboxLateReporter"

@Singleton
class OutboxLateReporter @Inject constructor(
    private val outbox: OutboxPort,
    private val delivery: OutboxDeliveryPort,
    private val leaseCoordination: OutboxLeaseCoordinationPort,
) {
    suspend fun reportRejected(commandId: String) {
        val rows = outbox.rejectedFor(commandId)
        if (rows.isEmpty()) return
        val fencing = rows.first().fencingToken
        val events = rows.map { row ->
            OutboxLateReportEvent(
                sequence = row.sequence,
                eventType = when (row.eventType) {
                    OutboxEventType.USSD_SCREEN -> "USSD_SCREEN"
                    OutboxEventType.RESULT -> "RESULT"
                },
                payloadJson = row.payload,
                timestampMs = row.createdAt,
            )
        }
        try {
            delivery.lateReport(commandId, fencing, events)
            Log.i(TAG, "Late-reported ${events.size} REJECTED event(s) commandId=$commandId")
        } catch (e: Exception) {
            Log.w(TAG, "Late-report failed commandId=$commandId", e)
        }
        leaseCoordination.clearIfHolding(commandId)
    }
}
