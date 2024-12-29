package com.example.bingwahybrid.data.local.entity

import com.example.bingwahybrid.domain.enums.RescheduleMode
import java.util.UUID

data class RescheduleInfoEntity(
    val parentTransactionId: UUID? = null,
    val rescheduleMode: RescheduleMode,
    val time: Long,
)