package com.onebingwa.app.data.mappers

import com.onebingwa.app.data.local.entity.CommissionRateEntity
import com.onebingwa.app.domain.model.CommissionRate

fun CommissionRateEntity.toDomain(): CommissionRate {
    return CommissionRate(
        id = this.id,
        amount = this.amount,
        rate = this.rate,
        updatedAt = this.updatedAt,
    )
}