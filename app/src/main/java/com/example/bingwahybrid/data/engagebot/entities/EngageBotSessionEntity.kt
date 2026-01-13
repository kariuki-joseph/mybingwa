package com.example.bingwahybrid.data.engagebot.entities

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
    val lastInteractionTime: Long
)