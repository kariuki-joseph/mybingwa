package com.onebingwa.app.outbox.application.ports.outbound

import com.onebingwa.app.outbox.domain.OutboxEventType
import com.onebingwa.app.outbox.infrastructure.entity.OutboxEventEntity

interface OutboxPort {
    suspend fun append(
        commandId: String,
        fencingToken: Long,
        eventType: OutboxEventType,
        payloadJson: String,
    ): OutboxEventEntity

    suspend fun pendingCount(commandId: String): Int

    suspend fun pendingBatch(commandId: String, limit: Int = 32): List<OutboxEventEntity>

    suspend fun markSent(id: Long): Int

    suspend fun recordFailure(id: Long, error: String?): Int

    suspend fun rejectAllPending(commandId: String, error: String?): Int

    suspend fun rejectedFor(commandId: String): List<OutboxEventEntity>

    suspend fun commandsWithPending(): List<String>

    suspend fun pruneSent(before: Long): Int

    fun wakeRelay()
}
