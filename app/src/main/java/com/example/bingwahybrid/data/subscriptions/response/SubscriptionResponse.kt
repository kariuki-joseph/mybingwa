package com.example.bingwahybrid.data.subscriptions.response

import com.example.bingwahybrid.domain.enums.SubscriptionType

data class SubscriptionResponse(
    val featureCode: String,
    val type: SubscriptionType,
    val limit: Long,
    val deviceId: String
)