package com.onebingwa.app.outbox.infrastructure.adapters

import com.onebingwa.app.outbox.application.ports.outbound.OutboxPort
import com.onebingwa.app.outbox.domain.OutboxEventType
import com.onebingwa.app.outbox.infrastructure.dao.OutboxDao
import com.onebingwa.app.outbox.infrastructure.entity.OutboxEventEntity
import com.onebingwa.app.outbox.infrastructure.relay.OutboxWakeSignal
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RoomOutboxAdapter @Inject constructor(
    private val dao: OutboxDao,
    private val wakeSignal: OutboxWakeSignal,
) : OutboxPort {
    override suspend fun append(
        commandId: String,
        fencingToken: Long,
        eventType: OutboxEventType,
        payloadJson: String,
    ): OutboxEventEntity = dao.append(
        commandId = commandId,
        fencingToken = fencingToken,
        eventType = eventType,
        payload = payloadJson,
    )

    override suspend fun pendingCount(commandId: String): Int = dao.pendingCount(commandId)

    override suspend fun pendingBatch(commandId: String, limit: Int): List<OutboxEventEntity> =
        dao.pendingBatch(commandId, limit)

    override suspend fun markSent(id: Long): Int = dao.markSent(id)

    override suspend fun recordFailure(id: Long, error: String?): Int =
        dao.recordFailure(id, error)

    override suspend fun rejectAllPending(commandId: String, error: String?): Int =
        dao.rejectAllPending(commandId, error)

    override suspend fun rejectedFor(commandId: String): List<OutboxEventEntity> =
        dao.rejectedFor(commandId)

    override suspend fun commandsWithPending(): List<String> = dao.commandsWithPending()

    override suspend fun pruneSent(before: Long): Int = dao.pruneSent(before)

    override fun wakeRelay() {
        wakeSignal.wake()
    }
}
