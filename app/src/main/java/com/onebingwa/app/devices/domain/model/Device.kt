package com.onebingwa.app.devices.domain.model

data class Device(
    val id: String,
    val deviceId: DeviceId,
    val name: String,
    val isOnline: Boolean,
    val lastSeen: Long?,
    val onlineUntil: Long? = null,
)