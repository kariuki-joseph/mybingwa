package com.example.bingwahybrid.data.remote.api.request

data class SubscriptionRequest(
    val packageId: String,
    val currentLimit: Long,
    val connectId: String,
    val appVersion: String,
    val osVersion: String,
    val deviceModel: String,
)