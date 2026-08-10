package com.onebingwa.app.domain.model

import com.onebingwa.app.domain.enums.AutoReplyType
import com.onebingwa.app.domain.enums.TransactionType

data class TransactionContext(
    val transaction: Transaction,
    val ussdCode: String? = null,
    val stopPipeline: Boolean = false,
    val stopReason: String? = null,
    val shouldSendAutoReply: Boolean = true,
    val autoReplyType: AutoReplyType? = null,
    val isDryRun: Boolean = transaction.type == TransactionType.DRY_RUN,
)
