package com.onebingwa.app.outbox.application.ports.outbound

interface OutboxDeliveryPort {
    suspend fun reportResult(
        commandId: String,
        fencingToken: Long,
        sequence: Long,
        status: String,
        message: String?,
    )

    suspend fun reportUssdScreen(
        commandId: String,
        fencingToken: Long,
        sequence: Long,
        message: String,
        timestampMs: Long = System.currentTimeMillis(),
    )

    suspend fun lateReport(
        commandId: String,
        fencingToken: Long,
        events: List<OutboxLateReportEvent>,
    )
}

data class OutboxLateReportEvent(
    val sequence: Long,
    val eventType: String,
    val payloadJson: String,
    val timestampMs: Long,
)
