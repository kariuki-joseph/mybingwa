package com.example.bingwahybrid.domain.engine.validation.enums

import com.example.bingwahybrid.domain.enums.TransactionStatus

sealed class ValidationResult {
    object Success : ValidationResult()
    class Failure(val status: TransactionStatus, val message: String) : ValidationResult()
}
