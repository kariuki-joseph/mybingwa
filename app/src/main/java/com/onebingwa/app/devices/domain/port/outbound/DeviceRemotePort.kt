package com.onebingwa.app.devices.domain.port.outbound

import com.onebingwa.app.devices.domain.model.Device
import com.onebingwa.app.devices.domain.model.DeviceId

interface DeviceRemotePort {
    suspend fun claim(): Device

    suspend fun renewLease(deviceId: DeviceId): Device

    /** Best-effort: clear the server online lease (Centrifugo disconnect). */
    suspend fun markOffline(deviceId: DeviceId)
}
