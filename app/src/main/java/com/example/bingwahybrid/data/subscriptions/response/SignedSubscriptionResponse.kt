package com.example.bingwahybrid.data.subscriptions.response

data class SignedSubscriptionResponse(
    val success: Boolean,
    val message: String,
    val data: SubscriptionResponse,
    val signature: String,
    val algorithm: String
)

