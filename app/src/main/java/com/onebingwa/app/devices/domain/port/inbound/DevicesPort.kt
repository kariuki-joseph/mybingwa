package com.onebingwa.app.devices.domain.port.inbound

import com.onebingwa.app.devices.domain.model.Device

/**
 * Application-facing port for claimed/named devices.
 */
interface DevicesPort {
    /** Returns the cached local device, or claims a new memorable id when none is stored. */
    suspend fun getOrClaimCurrentDevice(): Device

    fun getCachedCurrentDevice(): Device?

    suspend fun listMyDevices(): List<Device>

    suspend fun renameDevice(deviceId: String, name: String): Device

    suspend fun deleteDevice(deviceId: String)
}
