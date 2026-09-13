package com.onebingwa.app.devices.infrastructure.mapper

import com.onebingwa.app.devices.domain.model.Device
import com.onebingwa.app.devices.infrastructure.dto.CachedDeviceDto
import com.onebingwa.app.devices.infrastructure.dto.DeviceDto

fun DeviceDto.toDomain() = Device.reconstitute(
    id = id,
    deviceId = deviceId,
    name = name,
)

fun CachedDeviceDto.toDomain() = Device.reconstitute(
    id = id,
    deviceId = deviceId,
    name = name,
)

fun Device.toCachedDto() = CachedDeviceDto(
    id = id,
    deviceId = deviceId,
    name = name,
)
