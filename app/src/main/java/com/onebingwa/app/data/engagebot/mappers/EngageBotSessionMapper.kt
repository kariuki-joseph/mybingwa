package com.onebingwa.app.data.engagebot.mappers

import com.onebingwa.app.data.engagebot.entities.EngageBotSessionEntity
import com.onebingwa.app.domain.customers.model.Customer
import com.onebingwa.app.domain.engagebot.model.EngageBotSession
import com.onebingwa.app.domain.model.Transaction

fun EngageBotSession.toEntity(): EngageBotSessionEntity {
    return EngageBotSessionEntity(
        customerId = customer.engageBotSessionId(),
        transactionId = transaction.id.toString(),
        isActive = isActive,
        invalidAttemptCount = invalidAttemptCount,
        lastInteractionTime = lastInteractionTime,
        engagedAmount = this.engagedAmount,
        engageMessage = this.engageMessage,
        isTopUp = this.isTopUp,
    )
}

fun EngageBotSessionEntity.toDomain(
    customer: Customer,
    transaction: Transaction,
): EngageBotSession {
    return EngageBotSession(
        customer = customer,
        transaction = transaction,
        isActive = isActive,
        invalidAttemptCount = invalidAttemptCount,
        lastInteractionTime = lastInteractionTime,
        engagedAmount = engagedAmount,
        engageMessage = engageMessage,
        isTopUp = isTopUp,
    )
}