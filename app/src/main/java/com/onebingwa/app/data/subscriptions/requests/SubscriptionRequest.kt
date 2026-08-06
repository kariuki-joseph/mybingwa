package com.onebingwa.app.data.subscriptions.requests

import com.onebingwa.app.core.proguard.KeepApiModel

@KeepApiModel
data class SubscriptionRequest(
    val featurePassId: String,
    val deviceId: String,
    val connectId: String,
    val currentLimit: Long,
    val appVersion: String,
    val osVersion: String,
    val deviceModel: String,
)