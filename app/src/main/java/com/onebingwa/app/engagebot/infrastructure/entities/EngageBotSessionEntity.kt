package com.onebingwa.app.engagebot.infrastructure.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(
    tableName = "engage_bot_session",
    indices = [androidx.room.Index(value = ["transactionId"])]
)
data class EngageBotSessionEntity(
    @PrimaryKey
    val customerId: String,
    val transactionId: String,
    val isActive: Boolean,
    val invalidAttemptCount: Int,
    val lastInteractionTime: Long,
    @ColumnInfo(defaultValue = "0")
    val engagedAmount: Int = 0,
    val engageMessage: String? = null,
    @ColumnInfo(defaultValue = "0")
    val isTopUp: Boolean = false,
)