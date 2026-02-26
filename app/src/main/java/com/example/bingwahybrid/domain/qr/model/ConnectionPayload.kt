package com.example.bingwahybrid.domain.qr.model

data class ConnectionPayload(
    val deviceId: String,
    val connectId: String,
    val fcmToken: String,
    val appName: String,
    val deviceName: String,
    val url: String
)