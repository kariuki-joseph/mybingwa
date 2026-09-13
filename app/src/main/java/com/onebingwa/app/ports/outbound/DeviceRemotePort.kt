package com.onebingwa.app.ports.outbound

import com.onebingwa.app.devices.domain.model.Device

interface DeviceRemotePort {
    suspend fun claim(): Device

    suspend fun renewLease(deviceId: String): Device

    /** Best-effort: clear the server online lease (Centrifugo disconnect). */
    suspend fun markOffline(deviceId: String)
}
