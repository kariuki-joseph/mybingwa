package com.onebingwa.app.domain.engine.validation

import com.onebingwa.app.domain.engine.validation.enums.ValidationResult
import com.onebingwa.app.domain.enums.SubscriptionType
import com.onebingwa.app.domain.enums.TransactionType
import com.onebingwa.app.domain.features.enums.FeatureCodes
import com.onebingwa.app.domain.model.Transaction
import com.onebingwa.app.domain.subscriptions.repository.SubscriptionRepository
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
    private val featureCode = FeatureCodes.SUBSCRIPTION_ONEBINGWA

    override suspend fun validate(transaction: Transaction): ValidationResult {
        if (transaction.type in excludedTypes) return ValidationResult.Success

        val activeSubscriptions = subscriptionRepository.getActiveSubscriptions()
            .filter { it.featureCode == featureCode }

        val hasUnlimited = activeSubscriptions.any { it.type == SubscriptionType.UNLIMITED }

        if (!hasUnlimited) {
            subscriptionRepository.decrementTokens(featureCode, 1)
        }
        return ValidationResult.Success
    }
}