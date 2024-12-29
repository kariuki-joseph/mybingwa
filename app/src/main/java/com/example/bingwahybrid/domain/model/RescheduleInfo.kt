package com.example.bingwahybrid.domain.model

import com.example.bingwahybrid.domain.enums.RescheduleMode
import java.util.UUID

data class RescheduleInfo(
    val parentTransactionId: UUID? = null,
    val time: Long,
    val rescheduleMode: RescheduleMode = RescheduleMode.ONCE,
)