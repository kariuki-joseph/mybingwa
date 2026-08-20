package com.onebingwa.app.devices.infrastructure.adapter

import com.onebingwa.app.devices.domain.model.Device
import com.onebingwa.app.devices.domain.port.inbound.DevicesPort
import com.onebingwa.app.devices.domain.port.outbound.DeviceLocalStorePort
import com.onebingwa.app.devices.domain.port.outbound.DeviceRemotePort
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DevicesAdapter @Inject constructor(
    private val remote: DeviceRemotePort,
    private val localStore: DeviceLocalStorePort,
) : DevicesPort {

    private val currentDeviceMutex = Mutex()
    private val _currentDevice = MutableStateFlow(localStore.get())

    override suspend fun getOrClaimCurrentDevice(): Device = currentDeviceMutex.withLock {
        cachedOrStore()?.let { return it }
        val claimed = remote.claim()
        withContext(NonCancellable) {
            persist(claimed)
        }
        claimed
    }

    override fun getCachedCurrentDevice(): Device? = cachedOrStore()

    override fun observeCurrentDevice(): Flow<Device?> = _currentDevice.asStateFlow()

    override suspend fun renameDevice(deviceId: String, name: String): Device {
        val renamed = remote.rename(deviceId, name)
        currentDeviceMutex.withLock {
            val cached = cachedOrStore()
            if (cached != null && cached.deviceId.equals(renamed.deviceId, ignoreCase = true)) {
                persist(renamed)
            }
        }
        return renamed
    }

    override suspend fun renewOnlineLease(): Device {
        val deviceId = currentDeviceMutex.withLock {
            cachedOrStore()?.deviceId
        } ?: getOrClaimCurrentDevice().deviceId

        val renewed = remote.renewLease(deviceId)
        currentDeviceMutex.withLock {
            persist(renewed)
        }
        return renewed
    }

    private fun cachedOrStore(): Device? {
        val fresh = localStore.get()
        if (_currentDevice.value != fresh) {
            _currentDevice.value = fresh
        }
        return fresh
    }

    private fun persist(device: Device) {
        localStore.save(device)
        _currentDevice.value = device
    }
}
