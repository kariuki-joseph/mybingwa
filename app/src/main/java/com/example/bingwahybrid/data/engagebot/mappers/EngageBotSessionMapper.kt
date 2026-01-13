package com.example.bingwahybrid.data.engagebot.mappers

import com.example.bingwahybrid.data.engagebot.entities.EngageBotSessionEntity
import com.example.bingwahybrid.domain.engagebot.model.EngageBotSession
import java.util.UUID

fun EngageBotSession.toEntity(): EngageBotSessionEntity {
    return EngageBotSessionEntity(
        customerId = this.customerId.toString(),
        transactionId = this.transactionId.toString(),
        isActive = this.isActive,
        invalidAttemptCount = this.invalidAttemptCount,
        lastInteractionTime = this.lastInteractionTime
    )
}


fun EngageBotSessionEntity.toDomain(): EngageBotSession {
    return EngageBotSession(
        customerId = UUID.fromString(this.customerId),
        transactionId = UUID.fromString(this.transactionId),
        isActive = this.isActive,
        invalidAttemptCount = this.invalidAttemptCount,
        lastInteractionTime = this.lastInteractionTime
    )
}