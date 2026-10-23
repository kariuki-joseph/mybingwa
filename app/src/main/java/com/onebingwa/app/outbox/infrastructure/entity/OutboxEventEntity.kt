package com.onebingwa.app.outbox.infrastructure.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.onebingwa.app.outbox.domain.OutboxEventType
import com.onebingwa.app.outbox.domain.OutboxState

@Entity(
    tableName = "outbox_events",
    indices = [
        Index(value = ["commandId", "sequence"], unique = true),
        Index(value = ["state", "commandId"]),
    ],
)
data class OutboxEventEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val commandId: String,
    val fencingToken: Long,
    val sequence: Long,
    val eventType: OutboxEventType,
    val payload: String,
    val state: OutboxState = OutboxState.PENDING,
    val attempts: Int = 0,
    val lastError: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val sentAt: Long? = null,
)
