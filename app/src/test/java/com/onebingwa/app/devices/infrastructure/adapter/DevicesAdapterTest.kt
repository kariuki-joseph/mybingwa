package com.onebingwa.app.devices.infrastructure.adapter

import com.onebingwa.app.devices.domain.model.Device
import com.onebingwa.app.devices.application.ports.outbound.DeviceLocalStorePort
import com.onebingwa.app.devices.application.ports.outbound.DeviceRemotePort
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicReference

class DevicesAdapterTest {

    private val claimedDevice = Device.create(
        id = "1",
        slug = "otter-7k",
        displayName = "Cedar",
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
        val adapter = DevicesAdapter(remote, localStore, mockk(relaxed = true))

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
        val adapter = DevicesAdapter(remote, localStore, mockk(relaxed = true))

        val result = adapter.getOrClaimCurrentDevice()

        assertEquals(claimedDevice, result)
        coVerify(exactly = 0) { remote.claim() }
    }

    @Test
    fun `renewOnlineLease updates the cached device`() = runTest {
        val localStore = InMemoryDeviceLocalStore().apply { save(claimedDevice) }
        val remote = mockk<DeviceRemotePort>()
        val renewed = claimedDevice.copy(displayName = "Cedar Till")
        coEvery { remote.renewLease("otter-7k") } returns renewed
        val adapter = DevicesAdapter(remote, localStore, mockk(relaxed = true))

        val result = adapter.renewOnlineLease()

        assertEquals(renewed, result)
        assertEquals(renewed, adapter.getCachedCurrentDevice())
        coVerify(exactly = 1) { remote.renewLease("otter-7k") }
    }

    @Test
    fun `markOffline notifies the remote when a device is cached`() = runTest {
        val localStore = InMemoryDeviceLocalStore().apply { save(claimedDevice) }
        val remote = mockk<DeviceRemotePort>(relaxed = true)
        val adapter = DevicesAdapter(remote, localStore, mockk(relaxed = true))

        adapter.markOffline()

        coVerify(exactly = 1) { remote.markOffline("otter-7k") }
    }

    @Test
    fun `markOffline is a no-op without a cached device`() = runTest {
        val remote = mockk<DeviceRemotePort>(relaxed = true)
        val adapter = DevicesAdapter(remote, InMemoryDeviceLocalStore(), mockk(relaxed = true))

        adapter.markOffline()

        coVerify(exactly = 0) { remote.markOffline("otter-7k") }
    }

    @Test
    fun `acceptJoinedDevice stores the enrolled device without claiming`() = runTest {
        val localStore = InMemoryDeviceLocalStore()
        val remote = mockk<DeviceRemotePort>(relaxed = true)
        val adapter = DevicesAdapter(remote, localStore, mockk(relaxed = true))
        val joined = claimedDevice.copy(displayName = "falcon-wf", slug = "falcon-wf")

        adapter.acceptJoinedDevice(joined)

        assertEquals(joined, adapter.getCachedCurrentDevice())
        coVerify(exactly = 0) { remote.claim() }
    }

    @Test
    fun `applyAssignedName updates the cached display name without claiming`() = runTest {
        val localStore = InMemoryDeviceLocalStore().apply { save(claimedDevice) }
        val remote = mockk<DeviceRemotePort>(relaxed = true)
        val adapter = DevicesAdapter(remote, localStore, mockk(relaxed = true))

        adapter.applyAssignedName("Kitchen till")

        assertEquals("Kitchen till", adapter.getCachedCurrentDevice()?.displayName)
        coVerify(exactly = 0) { remote.claim() }
    }

    @Test
    fun `clearCurrentDevice removes the cached device`() = runTest {
        val localStore = InMemoryDeviceLocalStore().apply { save(claimedDevice) }
        val adapter = DevicesAdapter(mockk(relaxed = true), localStore, mockk(relaxed = true))

        adapter.clearCurrentDevice()

        assertNull(adapter.getCachedCurrentDevice())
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
