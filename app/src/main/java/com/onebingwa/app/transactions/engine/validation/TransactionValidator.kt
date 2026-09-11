package com.onebingwa.app.transactions.engine.validation

import com.onebingwa.app.transactions.engine.validation.enums.ValidationResult
import com.onebingwa.app.transactions.domain.model.Transaction

interface TransactionValidator {
    suspend fun validate(transaction: Transaction): ValidationResult
}