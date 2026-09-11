package com.onebingwa.app.engagebot.infrastructure.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "engage_bot")
data class EngageBotEntity(
    @PrimaryKey
    val id: Int = 0,
    val isActive: Boolean?,
    val engageMessage: String?,
    val successResponse: String?,
    val invalidInputResponse: String?,
    val sessionTimeoutResponse: String?,
    val sessionTimeoutMins: Int?,
)