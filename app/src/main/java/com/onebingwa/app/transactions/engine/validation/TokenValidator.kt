package com.onebingwa.app.transactions.engine.validation

import com.onebingwa.app.domain.enums.SubscriptionType
import com.onebingwa.app.domain.enums.TransactionType
import com.onebingwa.app.subscriptions.domain.repository.SubscriptionRepository
import com.onebingwa.app.transactions.domain.model.Transaction
import com.onebingwa.app.transactions.engine.validation.enums.ValidationResult
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TokenValidator @Inject constructor(
    private val subscriptionRepository: SubscriptionRepository
) : TransactionValidator {
    private val excludedTypes =
        setOf(
            TransactionType.SUBSCRIPTION_RENEWAL,
            TransactionType.AIRTIME_BALANCE_CHECK,
            TransactionType.DRY_RUN,
        )

    override suspend fun validate(transaction: Transaction): ValidationResult {
        if (transaction.type in excludedTypes) return ValidationResult.Success

        val activeSubscriptions = subscriptionRepository.getActiveSubscriptions()
        val hasUnlimited = activeSubscriptions.any { it.type == SubscriptionType.UNLIMITED }

        if (!hasUnlimited) {
            subscriptionRepository.decrementTokens(1)
        }
        return ValidationResult.Success
    }
}
