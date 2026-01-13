package com.example.bingwahybrid.domain.engagebot.model

import java.util.UUID

data class EngageBotSession(
    val customerId: UUID,
    val transactionId: UUID,
    val isActive: Boolean = false,
    val invalidAttemptCount: Int = 0,
    val lastInteractionTime: Long = System.currentTimeMillis()
)