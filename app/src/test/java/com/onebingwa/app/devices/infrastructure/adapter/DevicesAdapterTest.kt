package com.onebingwa.app.devices.infrastructure.adapter

import com.onebingwa.app.devices.domain.model.Device
import com.onebingwa.app.devices.domain.port.outbound.DeviceLocalStorePort
import com.onebingwa.app.devices.domain.port.outbound.DeviceRemotePort
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicReference

class DevicesAdapterTest {

    private val claimedDevice = Device(
        id = "1",
        deviceId = "device-1",
        name = "Cedar",
        isOnline = false,
        lastSeenIso = null,
    )

    @Test
    fun `getOrClaimCurrentDevice claims once when callers race on a new install`() = runTest {
        val localStore = InMemoryDeviceLocalStore()
        val remote = mockk<DeviceRemotePort>()
        val claimCount = AtomicInteger(0)
        coEvery { remote.claim() } coAnswers {
            claimCount.incrementAndGet()
            delay(50)
            claimedDevice
        }
        val adapter = DevicesAdapter(remote, localStore)

        val results = List(4) {
            async { adapter.getOrClaimCurrentDevice() }
        }.awaitAll()

        coVerify(exactly = 1) { remote.claim() }
        assertEquals(1, claimCount.get())
        assertTrue(results.all { it == claimedDevice })
        assertEquals(claimedDevice, adapter.getCachedCurrentDevice())
    }

    @Test
    fun `getOrClaimCurrentDevice reuses the cached device without claiming again`() = runTest {
        val localStore = InMemoryDeviceLocalStore().apply { save(claimedDevice) }
        val remote = mockk<DeviceRemotePort>(relaxed = true)
        val adapter = DevicesAdapter(remote, localStore)

        val result = adapter.getOrClaimCurrentDevice()

        assertEquals(claimedDevice, result)
        coVerify(exactly = 0) { remote.claim() }
    }

    @Test
    fun `renewOnlineLease updates the cached device`() = runTest {
        val localStore = InMemoryDeviceLocalStore().apply { save(claimedDevice) }
        val remote = mockk<DeviceRemotePort>()
        val renewed = claimedDevice.copy(isOnline = true, lastSeenIso = "2026-08-20T12:00:00Z")
        coEvery { remote.renewLease("device-1") } returns renewed
        val adapter = DevicesAdapter(remote, localStore)

        val result = adapter.renewOnlineLease()

        assertEquals(renewed, result)
        assertEquals(renewed, adapter.getCachedCurrentDevice())
        coVerify(exactly = 1) { remote.renewLease("device-1") }
    }

    private class InMemoryDeviceLocalStore : DeviceLocalStorePort {
        private val stored = AtomicReference<Device?>(null)

        override fun get(): Device? = stored.get()

        override fun save(device: Device) {
            stored.set(device)
        }

        override fun clear() {
            stored.set(null)
        }
    }
}
