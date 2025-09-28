package com.example.bingwahybrid.domain.model

import com.example.bingwahybrid.domain.enums.AutoReplyType

data class TransactionContext(
    val transaction: Transaction,
    val ussdCode: String? = null,
    val stopPipeline: Boolean = false,
    val stopReason: String? = null,
    val shouldSendAutoReply: Boolean = true,
    val autoReplyType: AutoReplyType? = null,
)