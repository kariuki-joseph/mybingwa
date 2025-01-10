package com.example.bingwahybrid.domain.model

import java.util.UUID

sealed class SubscriptionPlan {
    data class UnlimitedPlan(val subscriptionPackageId: UUID, val expirationTime: Long) : SubscriptionPlan()
    data class LimitedPlan(val subscriptionPackageId: UUID, val remainingTokens: Int) : SubscriptionPlan()

    fun isExpired(currentTime: Long): Boolean {
        return when (this) {
            is UnlimitedPlan -> currentTime >= expirationTime
            is LimitedPlan -> remainingTokens <= 0
        }
    }
}
