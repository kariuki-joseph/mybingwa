package com.example.bingwahybrid.data.devices.response

import com.example.bingwahybrid.domain.enums.AppState
import com.google.gson.annotations.SerializedName

data class DeviceResponse(
    @SerializedName("_id")
    val id: String,
    val connectId: String?,
    val appState: AppState,
    val deviceModel: String,
    val name: String?,
)