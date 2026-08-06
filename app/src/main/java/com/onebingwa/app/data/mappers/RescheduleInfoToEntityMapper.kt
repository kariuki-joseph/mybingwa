package com.onebingwa.app.data.mappers

import com.onebingwa.app.data.local.entity.RescheduleInfoEntity
import com.onebingwa.app.domain.model.RescheduleInfo

fun RescheduleInfo.toEntity(): RescheduleInfoEntity {
    return RescheduleInfoEntity(
        parentTransactionId = parentTransactionId,
        rescheduleMode = rescheduleMode,
        time = time
    )
}