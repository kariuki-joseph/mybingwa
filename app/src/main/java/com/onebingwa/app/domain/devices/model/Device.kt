package com.onebingwa.app.domain.devices.model

import com.onebingwa.app.domain.enums.AppState

data class Device(
    val id: String,
    val connectId: String?,
    val appState: AppState,
    val deviceModel: String,
    val name: String?,
)