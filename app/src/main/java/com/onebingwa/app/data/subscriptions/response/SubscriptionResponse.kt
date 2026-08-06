package com.onebingwa.app.data.subscriptions.response

import com.onebingwa.app.core.proguard.KeepApiModel
import com.onebingwa.app.domain.enums.SubscriptionType

@KeepApiModel
data class SubscriptionResponse(
    val featureCode: String,
    val type: SubscriptionType,
    val limit: Long,
    val deviceId: String
)