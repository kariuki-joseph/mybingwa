package com.onebingwa.app.domain.engine.validation

import com.onebingwa.app.domain.engine.validation.enums.ValidationResult
import com.onebingwa.app.domain.enums.TransactionStatus
import com.onebingwa.app.domain.model.Transaction
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class StatusValidator @Inject constructor() : TransactionValidator {
    override suspend fun validate(transaction: Transaction): ValidationResult {
        return if (transaction.status == TransactionStatus.SUCCESS) {
            ValidationResult.Failure(TransactionStatus.SUCCESS, "Transaction already completed")
        } else ValidationResult.Success
    }
}