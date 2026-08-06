package com.onebingwa.app.data.local.entity

import com.onebingwa.app.domain.enums.RescheduleMode
import java.util.UUID

data class RescheduleInfoEntity(
    val parentTransactionId: UUID? = null,
    val rescheduleMode: RescheduleMode,
    val time: Long,
)