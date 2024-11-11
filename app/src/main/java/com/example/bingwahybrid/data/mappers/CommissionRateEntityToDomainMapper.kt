package com.example.bingwahybrid.data.mappers

import com.example.bingwahybrid.data.local.entity.CommissionRateEntity
import com.example.bingwahybrid.domain.model.CommissionRate

fun CommissionRateEntity.toDomain(): CommissionRate {
    return CommissionRate(
        id = this.id,
        amount = this.amount,
        rate = this.rate,
        updatedAt = this.updatedAt,
    )
}