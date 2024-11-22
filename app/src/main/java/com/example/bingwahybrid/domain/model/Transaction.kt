package com.example.bingwahybrid.domain.model

import com.example.bingwahybrid.data.enums.TransactionStatus
import java.util.UUID

data class Transaction(
    val id: UUID,
    val amount: Int,
    val time: Long = System.currentTimeMillis(),
    val mpesaMessage: String = "",
    val responseMessage: String = "",
    val status: TransactionStatus = TransactionStatus.SCHEDULED,
    val customer: Customer,
    val offer: Offer?,
    val isRescheduled: Boolean = false
)