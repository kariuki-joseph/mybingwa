package com.example.bingwahybrid.domain.subscriptions.model

data class SignedSubscription(
    val data: Subscription,
    val signature: String,
)