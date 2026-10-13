package com.onebingwa.app.devices.application.ports.inbound

/**
 * Cross-feature port for the local FCM token cache
 * (distinct from [DevicesPort], which owns the claimed local device identity).
 *
 * Remote registration is [com.onebingwa.app.devices.application.ports.outbound.DeviceRemotePort.registerFcmToken].
 */
interface DeviceRegistryPort {
    suspend fun updateDeviceToken(connectId: String, token: String)

    fun getMyFcmToken(): String?
}
