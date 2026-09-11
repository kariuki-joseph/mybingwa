package com.onebingwa.app.devices.domain.port.inbound

/**
 * Cross-feature port for the legacy FCM token cache
 * (distinct from [DevicesPort], which owns the claimed local device identity).
 *
 * Remote FCM registration against connect-id paths was removed; tokens are stored locally only.
 */
interface DeviceRegistryPort {
    suspend fun updateDeviceToken(connectId: String, token: String)

    fun getMyFcmToken(): String?
}
