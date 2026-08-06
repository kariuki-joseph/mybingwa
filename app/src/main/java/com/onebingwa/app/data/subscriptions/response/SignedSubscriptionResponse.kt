package com.onebingwa.app.data.subscriptions.response

import com.onebingwa.app.core.proguard.KeepApiModel

@KeepApiModel
data class SignedSubscriptionResponse(
    val success: Boolean,
    val message: String,
    val data: SubscriptionResponse,
    val signature: String,
    val algorithm: String
)