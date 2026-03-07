package com.example.bingwahybrid.domain.engine.validation

import com.example.bingwahybrid.domain.engine.validation.enums.ValidationResult
import com.example.bingwahybrid.domain.model.Transaction

interface TransactionValidator {
    suspend fun validate(transaction: Transaction): ValidationResult
}