package com.onebingwa.app.domain.engine.validation.enums

import com.onebingwa.app.domain.enums.TransactionStatus

sealed class ValidationResult {
    object Success : ValidationResult()
    class Failure(val status: TransactionStatus, val message: String) : ValidationResult()
}
