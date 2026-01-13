package com.example.bingwahybrid.data.subscriptions.requests

data class SubscriptionRequest(
    val featurePassId: String,
    val deviceId: String,
    val connectId: String,
    val currentLimit: Long,
    val appVersion: String,
    val osVersion: String,
    val deviceModel: String,
)