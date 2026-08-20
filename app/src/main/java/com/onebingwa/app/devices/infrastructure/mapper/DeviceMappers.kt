package com.onebingwa.app.devices.infrastructure.mapper

import com.onebingwa.app.devices.domain.model.Device
import com.onebingwa.app.devices.infrastructure.dto.DeviceDto

fun DeviceDto.toDomain() = Device(
    id = id,
    deviceId = deviceId,
    name = name,
    isOnline = isOnline,
    lastSeenIso = lastSeen,
    onlineUntilIso = onlineUntil,
)

fun Device.toDto() = DeviceDto(
    id = id,
    deviceId = deviceId,
    name = name,
    isOnline = isOnline,
    lastSeen = lastSeenIso,
    onlineUntil = onlineUntilIso,
)
