package com.onebingwa.app.transactions.domain.model

data class TransactionContext(
    val transaction: Transaction,
    val ussdCode: String? = null,
    val stopPipeline: Boolean = false,
    val stopReason: String? = null,
    val isDryRun: Boolean = false,
)