package com.example.bingwahybrid.data.devices.mappers

import com.example.bingwahybrid.data.devices.response.DeviceResponse
import com.example.bingwahybrid.domain.devices.model.Device

fun DeviceResponse.toDomain() = Device(
    id = id,
    connectId = connectId,
    appState = appState,
    deviceModel = deviceModel,
    name = name
)