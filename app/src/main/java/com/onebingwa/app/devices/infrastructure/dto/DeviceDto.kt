package com.onebingwa.app.devices.infrastructure.dto

import com.google.gson.annotations.SerializedName
import com.onebingwa.app.proguard.KeepApiModel

@KeepApiModel
data class DeviceDto(
    val id: String,
    @SerializedName(value = "slug", alternate = ["device_id", "deviceId"])
    val slug: String,
    @SerializedName(value = "display_name", alternate = ["displayName", "name", "label"])
    val displayName: String,
    val model: String? = null,
    val tags: List<String> = emptyList(),
)

@KeepApiModel
data class ClaimDeviceRequest(
    @SerializedName("public_key")
    val publicKey: String,
)

@KeepApiModel
data class RegisterDeviceFcmTokenRequest(
    @SerializedName("fcm_token")
    val fcmToken: String,
)

/** Local cache only — identity fields for the claimed device. */
@KeepApiModel
data class CachedDeviceDto(
    val id: String,
    @SerializedName(value = "slug", alternate = ["device_id"])
    val slug: String,
    @SerializedName(value = "display_name", alternate = ["name"])
    val displayName: String,
)
