package com.onebingwa.app.devices.infrastructure.adapter

import com.onebingwa.app.devices.domain.model.Device
import com.onebingwa.app.devices.application.ports.inbound.DevicesPort
import com.onebingwa.app.devices.application.ports.outbound.DeviceLocalStorePort
import com.onebingwa.app.devices.application.ports.outbound.DeviceRemotePort
import com.onebingwa.app.security.domain.DeviceIdProvider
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
    private val deviceIdProvider: DeviceIdProvider,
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

    override suspend fun renewOnlineLease(): Device {
        val slug = currentDeviceMutex.withLock {
            cachedOrStore()?.slug
        } ?: throw Exception("Scan a group QR to join this device")

        val renewed = remote.renewLease(slug)
        currentDeviceMutex.withLock {
            persist(renewed)
        }
        return renewed
    }

    override suspend fun markOffline() {
        val slug = currentDeviceMutex.withLock {
            cachedOrStore()?.slug
        } ?: return

        remote.markOffline(slug)
    }

    override suspend fun acceptJoinedDevice(device: Device) {
        currentDeviceMutex.withLock {
            persist(device)
        }
    }

    override suspend fun applyAssignedName(name: String) {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return
        currentDeviceMutex.withLock {
            val cached = cachedOrStore() ?: return
            persist(cached.rename(trimmed))
        }
    }

    override suspend fun clearCurrentDevice() {
        currentDeviceMutex.withLock {
            localStore.clear()
            deviceIdProvider.clearDeviceId()
            _currentDevice.value = null
        }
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
        deviceIdProvider.setDeviceId(device.id)
        _currentDevice.value = device
    }
}
