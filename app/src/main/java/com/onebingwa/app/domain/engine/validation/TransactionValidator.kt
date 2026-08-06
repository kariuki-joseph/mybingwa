package com.onebingwa.app.domain.engine.validation

import com.onebingwa.app.domain.engine.validation.enums.ValidationResult
import com.onebingwa.app.domain.model.Transaction

interface TransactionValidator {
    suspend fun validate(transaction: Transaction): ValidationResult
}