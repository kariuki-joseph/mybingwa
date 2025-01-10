package com.example.bingwahybrid.data.mappers

import com.example.bingwahybrid.data.local.entity.SubscriptionPlanEntity
import com.example.bingwahybrid.domain.enums.SubscriptionType
import com.example.bingwahybrid.domain.model.SubscriptionPlan

fun SubscriptionPlanEntity.toDomain(): SubscriptionPlan {
    val id = subscriptionPackageId
    return when (type) {
        SubscriptionType.UNLIMITED -> SubscriptionPlan.UnlimitedPlan(id,expirationTime)
        SubscriptionType.LIMITED -> SubscriptionPlan.LimitedPlan(id,remainingTokens)
    }
}