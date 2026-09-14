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
    val model: String? = null,
    val tags: List<String> = emptyList(),
)

/** Local cache only — identity fields for the claimed device. */
@KeepApiModel
data class CachedDeviceDto(
    val id: String,
    @SerializedName("device_id")
    val deviceId: String,
    val name: String,
)
