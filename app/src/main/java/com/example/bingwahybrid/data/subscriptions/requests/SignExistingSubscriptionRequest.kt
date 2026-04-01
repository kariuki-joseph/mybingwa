package com.example.bingwahybrid.data.subscriptions.requests

import com.example.bingwahybrid.core.proguard.KeepApiModel
import com.example.bingwahybrid.domain.enums.SubscriptionType

@KeepApiModel
data class SignExistingSubscriptionRequest(
    val type: SubscriptionType,
    val currentLimit: Long,
    val deviceId: String,
    val featureCode: String
)