package com.example.bingwahybrid.domain.subscriptions.model

import com.example.bingwahybrid.domain.enums.SubscriptionType

data class Subscription(
    val featureCode: String,
    val type: SubscriptionType,
    val limit: Long,
    val deviceId: String,
)

fun Subscription.isExpired(): Boolean {
    return when (type) {
        SubscriptionType.LIMITED -> limit <= 0
        SubscriptionType.UNLIMITED -> limit <= System.currentTimeMillis()
    }
}