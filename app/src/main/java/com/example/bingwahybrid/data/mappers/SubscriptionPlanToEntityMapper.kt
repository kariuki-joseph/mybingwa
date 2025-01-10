package com.example.bingwahybrid.data.mappers

import com.example.bingwahybrid.data.local.entity.SubscriptionPlanEntity
import com.example.bingwahybrid.domain.enums.SubscriptionType
import com.example.bingwahybrid.domain.model.SubscriptionPlan

fun SubscriptionPlan.toEntity(): SubscriptionPlanEntity {
    return when (this) {
        is SubscriptionPlan.UnlimitedPlan -> SubscriptionPlanEntity(
            subscriptionPackageId = subscriptionPackageId,
            type = SubscriptionType.UNLIMITED,
            expirationTime = expirationTime
        )
        is SubscriptionPlan.LimitedPlan -> SubscriptionPlanEntity(
            subscriptionPackageId = subscriptionPackageId,
            type = SubscriptionType.LIMITED,
            remainingTokens = remainingTokens
        )
    }
}