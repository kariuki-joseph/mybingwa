package com.onebingwa.app.transactions.infrastructure.entity

import java.util.UUID

data class RescheduleInfoEntity(
    val parentTransactionId: UUID? = null,
    val time: Long,
)
