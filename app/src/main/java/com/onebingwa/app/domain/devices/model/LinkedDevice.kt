package com.onebingwa.app.domain.devices.model

data class LinkedDevice(
    val deviceId: String,
    val fcmToken: String?,
    val deviceName: String,
    val url: String,
)