package com.onebingwa.app.outbox.infrastructure.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.onebingwa.app.outbox.domain.OutboxEventType
import com.onebingwa.app.outbox.domain.OutboxState
import com.onebingwa.app.outbox.infrastructure.entity.OutboxEventEntity

@Dao
interface OutboxDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(event: OutboxEventEntity): Long

    @Query(
        """
        SELECT COALESCE(MAX(sequence), 0) FROM outbox_events
        WHERE commandId = :commandId
        """
    )
    suspend fun maxSequence(commandId: String): Long

    @Transaction
    suspend fun append(
        commandId: String,
        fencingToken: Long,
        eventType: OutboxEventType,
        payload: String,
        createdAt: Long = System.currentTimeMillis(),
    ): OutboxEventEntity {
        val sequence = maxSequence(commandId) + 1
        val entity = OutboxEventEntity(
            commandId = commandId,
            fencingToken = fencingToken,
            sequence = sequence,
            eventType = eventType,
            payload = payload,
            state = OutboxState.PENDING,
            createdAt = createdAt,
        )
        val id = insert(entity)
        return entity.copy(id = id)
    }

    @Query(
        """
        SELECT * FROM outbox_events
        WHERE state = :state AND commandId = :commandId
        ORDER BY sequence ASC
        LIMIT :limit
        """
    )
    suspend fun pendingBatch(
        commandId: String,
        limit: Int = 32,
        state: OutboxState = OutboxState.PENDING,
    ): List<OutboxEventEntity>

    @Query(
        """
        SELECT COUNT(*) FROM outbox_events
        WHERE state = :state AND commandId = :commandId
        """
    )
    suspend fun pendingCount(
        commandId: String,
        state: OutboxState = OutboxState.PENDING,
    ): Int

    @Query(
        """
        UPDATE outbox_events
        SET state = :sent, sentAt = :sentAt, lastError = NULL
        WHERE id = :id AND state = :pending
        """
    )
    suspend fun markSent(
        id: Long,
        sentAt: Long = System.currentTimeMillis(),
        sent: OutboxState = OutboxState.SENT,
        pending: OutboxState = OutboxState.PENDING,
    ): Int

    @Query(
        """
        UPDATE outbox_events
        SET attempts = attempts + 1, lastError = :error
        WHERE id = :id AND state = :pending
        """
    )
    suspend fun recordFailure(
        id: Long,
        error: String?,
        pending: OutboxState = OutboxState.PENDING,
    ): Int

    @Query(
        """
        UPDATE outbox_events
        SET state = :rejected, lastError = :error
        WHERE commandId = :commandId AND state = :pending
        """
    )
    suspend fun rejectAllPending(
        commandId: String,
        error: String?,
        rejected: OutboxState = OutboxState.REJECTED,
        pending: OutboxState = OutboxState.PENDING,
    ): Int

    @Query(
        """
        SELECT * FROM outbox_events
        WHERE commandId = :commandId AND state = :rejected
        ORDER BY sequence ASC
        """
    )
    suspend fun rejectedFor(
        commandId: String,
        rejected: OutboxState = OutboxState.REJECTED,
    ): List<OutboxEventEntity>

    @Query(
        """
        SELECT DISTINCT commandId FROM outbox_events
        WHERE state = :pending
        ORDER BY commandId ASC
        """
    )
    suspend fun commandsWithPending(pending: OutboxState = OutboxState.PENDING): List<String>

    @Query(
        """
        DELETE FROM outbox_events
        WHERE state = :sent AND sentAt IS NOT NULL AND sentAt < :before
        """
    )
    suspend fun pruneSent(
        before: Long,
        sent: OutboxState = OutboxState.SENT,
    ): Int
}
