package com.onebingwa.app.domain.model

import com.onebingwa.app.domain.enums.AutoReplyType

data class TransactionContext(
    val transaction: Transaction,
    val ussdCode: String? = null,
    val stopPipeline: Boolean = false,
    val stopReason: String? = null,
    val shouldSendAutoReply: Boolean = true,
    val autoReplyType: AutoReplyType? = null,
)