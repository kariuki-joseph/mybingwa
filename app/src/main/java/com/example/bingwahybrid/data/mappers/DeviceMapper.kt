package com.example.bingwahybrid.data.mappers

import com.example.bingwahybrid.data.devices.response.DeviceResponse
import com.example.bingwahybrid.domain.devices.model.Device
import java.util.UUID

fun DeviceResponse.toDomain() = Device(
    id = id,
    connectId = connectId,
    appState = appState,
    deviceModel = deviceModel,
    name = name
)