package com.onebingwa.app.transactions.domain.model

import com.onebingwa.app.domain.enums.TransactionStatus
import com.onebingwa.app.offers.domain.model.Offer
import java.util.UUID

data class TransactionHistoryEntry(
    val id: UUID,
    val transactionId: UUID,
    val offer: Offer? = null,
    val response: String,
    val status: TransactionStatus,
    val time: Long,
)