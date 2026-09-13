package com.onebingwa.app.engagebot.domain.model

import com.onebingwa.app.engagebot.domain.EngageBotMessageTemplate
import com.onebingwa.app.ports.outbound.OfferStorePort
import com.onebingwa.app.transactions.domain.model.Transaction
import com.onebingwa.app.transactions.domain.model.TransactionParty

class EngageBotSession private constructor(
    val customer: TransactionParty,
    val transaction: Transaction,
    val isActive: Boolean = false,
    val invalidAttemptCount: Int = 0,
    val lastInteractionTime: Long = System.currentTimeMillis(),
    val engagedAmount: Int = 0,
    val engageMessage: String? = null,
    val isTopUp: Boolean = false,
) {
    fun isTopUpSession(): Boolean = isTopUp

    fun requiredTopUpAmount(): Int {
        val targetPrice = transaction.offer?.price ?: return 0
        return (targetPrice - engagedAmount).coerceAtLeast(0)
    }

    fun topUpMessageValues(): Map<String, String> {
        val topUpAmount = requiredTopUpAmount().toString()
        return EngageBotMessageTemplate.valuesFrom(transaction).toMutableMap().apply {
            put("top_up_amount", topUpAmount)
            put("amount", engagedAmount.toString())
        }
    }

    suspend fun acceptsTopUpAmount(
        additionalAmount: Int,
        offerRepository: OfferStorePort,
    ): Boolean {
        if (!isTopUp) return false
        if (additionalAmount <= 0) return false
        return offerRepository.getOfferByPrice(engagedAmount + additionalAmount) != null
    }

    fun copy(
        customer: TransactionParty = this.customer,
        transaction: Transaction = this.transaction,
        isActive: Boolean = this.isActive,
        invalidAttemptCount: Int = this.invalidAttemptCount,
        lastInteractionTime: Long = this.lastInteractionTime,
        engagedAmount: Int = this.engagedAmount,
        engageMessage: String? = this.engageMessage,
        isTopUp: Boolean = this.isTopUp,
    ): EngageBotSession = EngageBotSession(
        customer = customer,
        transaction = transaction,
        isActive = isActive,
        invalidAttemptCount = invalidAttemptCount,
        lastInteractionTime = lastInteractionTime,
        engagedAmount = engagedAmount,
        engageMessage = engageMessage,
        isTopUp = isTopUp,
    )

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is EngageBotSession) return false
        return customer == other.customer &&
            transaction == other.transaction &&
            isActive == other.isActive &&
            invalidAttemptCount == other.invalidAttemptCount &&
            lastInteractionTime == other.lastInteractionTime &&
            engagedAmount == other.engagedAmount &&
            engageMessage == other.engageMessage &&
            isTopUp == other.isTopUp
    }

    override fun hashCode(): Int {
        var result = customer.hashCode()
        result = 31 * result + transaction.hashCode()
        result = 31 * result + isActive.hashCode()
        result = 31 * result + invalidAttemptCount
        result = 31 * result + lastInteractionTime.hashCode()
        result = 31 * result + engagedAmount
        result = 31 * result + (engageMessage?.hashCode() ?: 0)
        result = 31 * result + isTopUp.hashCode()
        return result
    }

    companion object {
        fun create(
            customer: TransactionParty,
            transaction: Transaction,
            isActive: Boolean = false,
            invalidAttemptCount: Int = 0,
            lastInteractionTime: Long = System.currentTimeMillis(),
            engagedAmount: Int = 0,
            engageMessage: String? = null,
            isTopUp: Boolean = false,
        ): EngageBotSession {
            require(customer.phone.isNotBlank()) { "EngageBot session requires a customer phone" }
            require(engagedAmount >= 0) { "EngageBot engagedAmount must be non-negative" }
            require(invalidAttemptCount >= 0) { "EngageBot invalidAttemptCount must be non-negative" }
            if (isTopUp) {
                require(transaction.offer != null) { "Top-up EngageBot session requires an offer" }
            }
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

        fun reconstitute(
            customer: TransactionParty,
            transaction: Transaction,
            isActive: Boolean = false,
            invalidAttemptCount: Int = 0,
            lastInteractionTime: Long = System.currentTimeMillis(),
            engagedAmount: Int = 0,
            engageMessage: String? = null,
            isTopUp: Boolean = false,
        ): EngageBotSession = EngageBotSession(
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
}
