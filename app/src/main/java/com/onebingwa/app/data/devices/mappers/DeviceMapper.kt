package com.onebingwa.app.data.devices.mappers

import com.onebingwa.app.data.devices.response.DeviceResponse
import com.onebingwa.app.domain.devices.model.Device

fun DeviceResponse.toDomain() = Device(
    id = id,
    connectId = connectId,
    appState = appState,
    deviceModel = deviceModel,
    name = name
)