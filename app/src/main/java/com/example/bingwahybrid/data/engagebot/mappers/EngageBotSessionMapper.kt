package com.example.bingwahybrid.data.engagebot.mappers

import com.example.bingwahybrid.data.engagebot.entities.EngageBotSessionEntity
import com.example.bingwahybrid.domain.engagebot.model.EngageBotSession

fun EngageBotSession.toEntity(): EngageBotSessionEntity {
    return EngageBotSessionEntity(
        customerId = customer.engageBotSessionId(),
        transactionId = transaction.id.toString(),
        isActive = isActive,
        invalidAttemptCount = invalidAttemptCount,
        lastInteractionTime = lastInteractionTime,
    )
}
