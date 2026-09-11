package com.onebingwa.app.transactions.infrastructure.mapper

import com.onebingwa.app.transactions.infrastructure.entity.RescheduleInfoEntity
import com.onebingwa.app.transactions.domain.model.RescheduleInfo

fun RescheduleInfoEntity.toDomain(): RescheduleInfo {
    return RescheduleInfo(
        parentTransactionId = parentTransactionId,
        rescheduleMode = rescheduleMode,
        time = this.time,
    )
}