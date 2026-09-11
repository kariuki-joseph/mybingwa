package com.onebingwa.app.transactions.domain.model

import com.onebingwa.app.domain.enums.TransactionType

data class TransactionContext(
    val transaction: Transaction,
    val ussdCode: String? = null,
    val stopPipeline: Boolean = false,
    val stopReason: String? = null,
    val isDryRun: Boolean = transaction.type == TransactionType.DRY_RUN,
)
