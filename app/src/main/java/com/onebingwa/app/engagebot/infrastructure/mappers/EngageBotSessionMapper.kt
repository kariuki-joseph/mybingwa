package com.onebingwa.app.engagebot.infrastructure.mappers

import com.onebingwa.app.engagebot.infrastructure.entities.EngageBotSessionEntity
import com.onebingwa.app.transactions.domain.model.TransactionParty
import com.onebingwa.app.engagebot.domain.model.EngageBotSession
import com.onebingwa.app.transactions.domain.model.Transaction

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
    customer: TransactionParty,
    transaction: Transaction,
): EngageBotSession {
    return EngageBotSession.reconstitute(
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