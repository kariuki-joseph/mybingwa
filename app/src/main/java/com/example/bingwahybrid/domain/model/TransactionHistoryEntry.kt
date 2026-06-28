package com.example.bingwahybrid.domain.model

import com.example.bingwahybrid.domain.enums.TransactionStatus
import com.example.bingwahybrid.domain.offers.model.Offer
import java.util.UUID

data class TransactionHistoryEntry(
    val id: UUID,
    val transactionId: UUID,
    val offer: Offer? = null,
    val response: String,
    val status: TransactionStatus,
    val time: Long,
)