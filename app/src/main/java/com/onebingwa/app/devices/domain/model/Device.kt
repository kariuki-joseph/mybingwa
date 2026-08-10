package com.onebingwa.app.devices.domain.model

data class Device(
    val id: String,
    val deviceId: String,
    val label: String,
    val isOnline: Boolean,
    val lastSeenIso: String?,
)
