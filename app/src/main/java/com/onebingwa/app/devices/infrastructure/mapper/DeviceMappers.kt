package com.onebingwa.app.devices.infrastructure.mapper

import com.onebingwa.app.devices.domain.model.Device
import com.onebingwa.app.devices.domain.model.DeviceId
import com.onebingwa.app.devices.infrastructure.dto.CachedDeviceDto
import com.onebingwa.app.devices.infrastructure.dto.DeviceDto
import com.onebingwa.app.domain.utils.toLocalTime

fun DeviceDto.toDomain() = Device(
    id = id,
    deviceId = DeviceId.parse(deviceId),
    name = name,
    isOnline = isOnline,
    lastSeen = lastSeen.toLocalTime(),
    onlineUntil = onlineUntil.toLocalTime(),
)

fun CachedDeviceDto.toDomain() = Device(
    id = id,
    deviceId = DeviceId.parse(deviceId),
    name = name,
    isOnline = isOnline,
    lastSeen = lastSeen,
    onlineUntil = onlineUntil,
)

fun Device.toCachedDto() = CachedDeviceDto(
    id = id,
    deviceId = deviceId.toString(),
    name = name,
    isOnline = isOnline,
    lastSeen = lastSeen,
    onlineUntil = onlineUntil,
)
