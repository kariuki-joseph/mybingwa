package com.onebingwa.app.home.domain

import com.onebingwa.app.domain.enums.TransactionStatus
import java.util.UUID

/** Safe home-list projection: server jobs only, no offer/USSD/customer payload. */
data class HomeDialingJob(
    val transactionId: UUID,
    val commandId: String,
    val status: TransactionStatus,
    val time: Long,
)
