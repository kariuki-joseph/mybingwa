package com.example.bingwahybrid.data.subscriptions.requests

import com.example.bingwahybrid.domain.enums.SubscriptionType

data class SignExistingSubscriptionRequest(
    val type: SubscriptionType,
    val currentLimit: Long,
    val deviceId: String
)
