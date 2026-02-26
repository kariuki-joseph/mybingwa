package com.example.bingwahybrid.domain.qr.model

data class QrCodePayload(
    val url: String,
    val deviceId: String,
    val fcmToken: String,
    val deviceName: String,
)