package com.onebingwa.app.devices.infrastructure.dto

import com.google.gson.annotations.SerializedName
import com.onebingwa.app.core.proguard.KeepApiModel

@KeepApiModel
data class DeviceDto(
    val id: String,
    @SerializedName("device_id")
    val deviceId: String,
    @SerializedName(value = "name", alternate = ["label"])
    val name: String,
    @SerializedName("is_online")
    val isOnline: Boolean = false,
    @SerializedName("last_seen")
    val lastSeen: String? = null,
    @SerializedName("online_until")
    val onlineUntil: String? = null,
)

@KeepApiModel
data class RenameDeviceRequest(
    val name: String,
)
