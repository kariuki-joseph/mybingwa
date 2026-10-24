package com.onebingwa.app.devices.application.ports.inbound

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

    suspend fun renewOnlineLease(): Device

    /** Best-effort: notify the server this device is offline (WS drop). */
    suspend fun markOffline()

    /** Persist the device assigned by a group join. Does not claim a new id. */
    suspend fun acceptJoinedDevice(device: Device)

    /** Apply a display name assigned by OnePortal. No worker-side rename API. */
    suspend fun applyAssignedName(name: String)

    suspend fun clearCurrentDevice()
}
