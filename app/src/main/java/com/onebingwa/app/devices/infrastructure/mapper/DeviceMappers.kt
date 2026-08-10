package com.onebingwa.app.devices.infrastructure.mapper

import com.onebingwa.app.devices.domain.model.Device
import com.onebingwa.app.devices.infrastructure.dto.DeviceDto

fun DeviceDto.toDomain() = Device(
    id = id,
    deviceId = deviceId,
    label = label,
    isOnline = isOnline,
    lastSeenIso = lastSeen,
)

fun Device.toDto() = DeviceDto(
    id = id,
    deviceId = deviceId,
    label = label,
    isOnline = isOnline,
    lastSeen = lastSeenIso,
)
