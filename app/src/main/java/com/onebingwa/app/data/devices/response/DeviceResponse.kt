package com.onebingwa.app.data.devices.response

import com.onebingwa.app.core.proguard.KeepApiModel
import com.onebingwa.app.domain.enums.AppState
import com.google.gson.annotations.SerializedName

@KeepApiModel
data class DeviceResponse(
    val id: String,
    val connectId: String?,
    val appState: AppState,
    val deviceModel: String,
    val name: String?,
)