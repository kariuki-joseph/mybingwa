package com.onebingwa.app.devices.domain.port.inbound

import com.onebingwa.app.devices.domain.model.Device
import kotlinx.coroutines.flow.Flow

/**
 * Application-facing port for the current claimed/named device.
 */
interface DevicesPort {
    /** Returns the cached local device, or claims a new memorable id when none is stored. */
    suspend fun getOrClaimCurrentDevice(): Device

    fun getCachedCurrentDevice(): Device?

    fun observeCurrentDevice(): Flow<Device?>

    suspend fun renameDevice(deviceId: String, name: String): Device

    suspend fun renewOnlineLease(): Device
}
