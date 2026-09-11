package com.onebingwa.app.transactions.engine.validation

import com.onebingwa.app.transactions.engine.validation.enums.ValidationResult
import com.onebingwa.app.domain.enums.TransactionStatus
import com.onebingwa.app.domain.enums.TransactionType
import com.onebingwa.app.transactions.domain.model.Transaction
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class OfferValidator @Inject constructor() : TransactionValidator {
    private val excludedTypes =
        setOf(TransactionType.SUBSCRIPTION_RENEWAL, TransactionType.AIRTIME_BALANCE_CHECK)

    override suspend fun validate(transaction: Transaction): ValidationResult {
        if (transaction.type in excludedTypes) return ValidationResult.Success

        val offer = transaction.offer
        return if (offer != null && !offer.isActive) {
            ValidationResult.Failure(
                TransactionStatus.FAILED_OFFER_DEACTIVATED,
                "Offer is not currently active. Please activate this offer before dialing"
            )
        } else ValidationResult.Success
    }
}