package com.onebingwa.app.devices.infrastructure.mapper

import com.onebingwa.app.devices.domain.model.Device
import com.onebingwa.app.devices.infrastructure.dto.CachedDeviceDto
import com.onebingwa.app.devices.infrastructure.dto.DeviceDto

fun DeviceDto.toDomain() = Device.reconstitute(
    id = id,
    slug = slug,
    displayName = displayName,
)

fun CachedDeviceDto.toDomain() = Device.reconstitute(
    id = id,
    slug = slug,
    displayName = displayName,
)

fun Device.toCachedDto() = CachedDeviceDto(
    id = id,
    slug = slug,
    displayName = displayName,
)
