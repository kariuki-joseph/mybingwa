package com.onebingwa.app.devices.domain.port.outbound

import com.onebingwa.app.devices.domain.model.Device

interface DeviceRemotePort {
    suspend fun claim(): Device

    suspend fun listMine(offset: Int = 0, limit: Int = 100): List<Device>

    suspend fun rename(deviceId: String, name: String): Device

    suspend fun delete(deviceId: String)
}
