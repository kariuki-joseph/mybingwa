package com.example.bingwahybrid.domain.engine.validation

import com.example.bingwahybrid.domain.engine.validation.enums.ValidationResult
import com.example.bingwahybrid.domain.enums.TransactionStatus
import com.example.bingwahybrid.domain.enums.TransactionType
import com.example.bingwahybrid.domain.model.Transaction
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