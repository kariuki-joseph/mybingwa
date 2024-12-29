package com.example.bingwahybrid.data.mappers

import com.example.bingwahybrid.data.local.entity.RescheduleInfoEntity
import com.example.bingwahybrid.domain.model.RescheduleInfo

fun RescheduleInfoEntity.toDomain(): RescheduleInfo {
    return RescheduleInfo(
        parentTransactionId = parentTransactionId,
        rescheduleMode = rescheduleMode,
        time = this.time,
    )
}