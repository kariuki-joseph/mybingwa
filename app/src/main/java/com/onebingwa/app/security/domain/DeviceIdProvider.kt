package com.onebingwa.app.security.domain

/**
 * Local storage for the server-assigned device UUID (claim/enroll response `id`).
 * Not derived from hashing the public key on device.
 */
interface DeviceIdProvider {
    fun getDeviceId(): String?
    fun setDeviceId(deviceId: String)
    fun clearDeviceId()
}