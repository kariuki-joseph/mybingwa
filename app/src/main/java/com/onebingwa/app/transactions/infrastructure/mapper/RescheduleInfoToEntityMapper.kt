package com.onebingwa.app.transactions.infrastructure.mapper

import com.onebingwa.app.transactions.infrastructure.entity.RescheduleInfoEntity
import com.onebingwa.app.transactions.domain.model.RescheduleInfo

fun RescheduleInfo.toEntity(): RescheduleInfoEntity {
    return RescheduleInfoEntity(
        parentTransactionId = parentTransactionId,
        rescheduleMode = rescheduleMode,
        time = time
    )
}