package com.onebingwa.app.subscriptions.domain.model

import com.onebingwa.app.domain.enums.SubscriptionType

data class Subscription(
    val code: String,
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
