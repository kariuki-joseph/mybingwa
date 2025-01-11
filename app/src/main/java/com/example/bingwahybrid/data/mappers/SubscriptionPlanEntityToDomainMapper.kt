package com.example.bingwahybrid.data.mappers

import com.example.bingwahybrid.data.local.entity.SubscriptionPlanEntity
import com.example.bingwahybrid.domain.enums.SubscriptionType
import com.example.bingwahybrid.domain.model.SubscriptionPlan

fun SubscriptionPlanEntity.toDomain(): SubscriptionPlan {
    return SubscriptionPlan(
        type = SubscriptionType.valueOf(this.type),
        limit = this.limit
    )
}