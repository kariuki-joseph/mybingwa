package com.onebingwa.app.transactions.engine.validation

import com.onebingwa.app.transactions.domain.model.Transaction
import com.onebingwa.app.transactions.engine.validation.enums.ValidationResult
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Feature-gated subscription checks were removed with the features catalog.
 * Kept as a no-op validator so the pipeline set stays stable.
 */
@Singleton
class SubscriptionValidator @Inject constructor() : TransactionValidator {
    override suspend fun validate(transaction: Transaction): ValidationResult {
        return ValidationResult.Success
    }
}
