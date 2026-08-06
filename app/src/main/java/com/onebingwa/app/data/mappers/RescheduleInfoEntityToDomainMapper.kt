package com.onebingwa.app.data.mappers

import com.onebingwa.app.data.local.entity.RescheduleInfoEntity
import com.onebingwa.app.domain.model.RescheduleInfo

fun RescheduleInfoEntity.toDomain(): RescheduleInfo {
    return RescheduleInfo(
        parentTransactionId = parentTransactionId,
        rescheduleMode = rescheduleMode,
        time = this.time,
    )
}