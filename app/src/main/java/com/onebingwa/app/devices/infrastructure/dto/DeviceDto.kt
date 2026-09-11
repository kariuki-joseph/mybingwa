package com.onebingwa.app.devices.infrastructure.dto

import com.google.gson.annotations.SerializedName
import com.onebingwa.app.core.proguard.KeepApiModel

/**
 * API **response** shape. `lastSeen` / `onlineUntil` are server-assigned ISO strings.
 * Never send this object (or those fields) in a request body.
 */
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

/** Local cache only. Timestamps are epoch millis from the last server response. */
@KeepApiModel
data class CachedDeviceDto(
    val id: String,
    @SerializedName("device_id")
    val deviceId: String,
    val name: String,
    @SerializedName("is_online")
    val isOnline: Boolean = false,
    @SerializedName("last_seen")
    val lastSeen: Long? = null,
    @SerializedName("online_until")
    val onlineUntil: Long? = null,
)
