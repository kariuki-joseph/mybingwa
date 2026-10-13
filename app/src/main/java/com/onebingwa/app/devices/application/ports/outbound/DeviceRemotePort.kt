package com.onebingwa.app.devices.application.ports.outbound

import com.onebingwa.app.devices.domain.model.Device

interface DeviceRemotePort {
    suspend fun claim(): Device

    suspend fun renewLease(slug: String): Device

    /** Best-effort: clear the server online lease (Centrifugo disconnect). */
    suspend fun markOffline(slug: String)

    /** Register or update this device FCM token. Success does not echo the token. */
    suspend fun registerFcmToken(token: String)
}
