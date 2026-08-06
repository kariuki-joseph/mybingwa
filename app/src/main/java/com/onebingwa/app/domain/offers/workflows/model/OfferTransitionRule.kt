package com.onebingwa.app.domain.offers.workflows.model

import com.onebingwa.app.domain.enums.TransactionStatus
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