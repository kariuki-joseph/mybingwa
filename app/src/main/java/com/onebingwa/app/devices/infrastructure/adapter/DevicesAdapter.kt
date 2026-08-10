package com.onebingwa.app.devices.infrastructure.adapter

import com.onebingwa.app.devices.domain.model.Device
import com.onebingwa.app.devices.domain.port.inbound.DevicesPort
import com.onebingwa.app.devices.domain.port.outbound.DeviceLocalStorePort
import com.onebingwa.app.devices.domain.port.outbound.DeviceRemotePort
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DevicesAdapter @Inject constructor(
    private val remote: DeviceRemotePort,
    private val localStore: DeviceLocalStorePort,
) : DevicesPort {

    override suspend fun getOrClaimCurrentDevice(): Device {
        localStore.get()?.let { return it }
        val claimed = remote.claim()
        localStore.save(claimed)
        return claimed
    }

    override fun getCachedCurrentDevice(): Device? = localStore.get()

    override suspend fun listMyDevices(): List<Device> = remote.listMine()

    override suspend fun renameDevice(deviceId: String, label: String): Device {
        val renamed = remote.rename(deviceId, label)
        val cached = localStore.get()
        if (cached != null && cached.deviceId.equals(renamed.deviceId, ignoreCase = true)) {
            localStore.save(renamed)
        }
        return renamed
    }
}
