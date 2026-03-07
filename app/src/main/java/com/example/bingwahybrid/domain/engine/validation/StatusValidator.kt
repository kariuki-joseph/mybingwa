package com.example.bingwahybrid.domain.engine.validation

import com.example.bingwahybrid.domain.engine.validation.enums.ValidationResult
import com.example.bingwahybrid.domain.enums.TransactionStatus
import com.example.bingwahybrid.domain.model.Transaction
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