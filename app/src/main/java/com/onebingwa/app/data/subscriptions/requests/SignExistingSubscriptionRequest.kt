package com.onebingwa.app.data.subscriptions.requests

import com.onebingwa.app.core.proguard.KeepApiModel
import com.onebingwa.app.domain.enums.SubscriptionType

@KeepApiModel
data class SignExistingSubscriptionRequest(
    val type: SubscriptionType,
    val currentLimit: Long,
    val deviceId: String,
    val featureCode: String
)