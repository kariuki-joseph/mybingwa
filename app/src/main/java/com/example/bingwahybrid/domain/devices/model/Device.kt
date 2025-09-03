package com.example.bingwahybrid.domain.devices.model

import com.example.bingwahybrid.domain.enums.AppState

data class Device(
    val id: String,
    val connectId: String?,
    val appState: AppState,
    val deviceModel: String,
    val name: String?,
)