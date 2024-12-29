package com.example.bingwahybrid.data.mappers

import com.example.bingwahybrid.data.local.entity.RescheduleInfoEntity
import com.example.bingwahybrid.domain.model.RescheduleInfo

fun RescheduleInfo.toEntity(): RescheduleInfoEntity {
    return RescheduleInfoEntity(
        parentTransactionId = parentTransactionId,
        rescheduleMode = rescheduleMode,
        time = time
    )
}