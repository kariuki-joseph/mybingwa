package com.example.bingwahybrid.domain.offers.workflows.model

import com.example.bingwahybrid.domain.enums.TransactionStatus
import java.util.UUID

data class OfferTransitionRule(
    val id: UUID,
    val sourceOfferId: UUID,
    val sourceTransactionStatus: TransactionStatus,
    val requireTopUp: Boolean = false,
    val topUpMessage: String? = null,
    val nextOfferId: UUID,
    val priority: Int = 0
)