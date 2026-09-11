package com.onebingwa.app.presentation.home

import com.onebingwa.app.application.home.HomeFacade
import com.onebingwa.app.centrifugo.domain.model.ConnectionState
import com.onebingwa.app.devices.domain.model.Device
import com.onebingwa.app.devices.domain.model.DeviceId
import com.onebingwa.app.devices.domain.port.inbound.DevicesPort
import com.onebingwa.app.domain.enums.AppState
import com.onebingwa.app.home.viewmodels.HomeViewModel
import com.onebingwa.app.testutil.fakes.FakeWorkerCredentialStore
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `keeps the signed-in device after group membership is cleared`() {
        val credentials = FakeWorkerCredentialStore()
        credentials.save("cred", "cluster-1", "Cedar Crew", emptyList())
        val device = Device(
            id = "1",
            deviceId = DeviceId.parse("otter-7k"),
            name = "Cedar",
            isOnline = false,
            lastSeen = null,
        )
        val devicesPort = mockk<DevicesPort> {
            every { observeCurrentDevice() } returns MutableStateFlow(device)
            every { getCachedCurrentDevice() } returns device
        }
        val viewModel = HomeViewModel(
            homeFacade = homeFacade(),
            devicesPort = devicesPort,
            workerCredentials = credentials,
        )

        credentials.clear()

        assertNotNull(viewModel.currentDevice.value)
        assertEquals("Cedar", viewModel.currentDevice.value?.name)
        assertEquals("otter-7k", viewModel.currentDevice.value?.deviceId.toString())
    }

    @Test
    fun `appState tracks the facade flow without a stale stopped snapshot`() {
        val appState = MutableStateFlow(AppState.STATE_RUNNING)
        val credentials = FakeWorkerCredentialStore()
        val devicesPort = mockk<DevicesPort> {
            every { observeCurrentDevice() } returns MutableStateFlow(null)
            every { getCachedCurrentDevice() } returns null
        }
        val viewModel = HomeViewModel(
            homeFacade = homeFacade(appState),
            devicesPort = devicesPort,
            workerCredentials = credentials,
        )

        assertEquals(AppState.STATE_RUNNING, viewModel.appState.value)
        appState.value = AppState.STATE_PAUSED
        assertEquals(AppState.STATE_PAUSED, viewModel.appState.value)
    }

    private fun homeFacade(
        appState: MutableStateFlow<AppState> = MutableStateFlow(AppState.STATE_STOPPED),
    ): HomeFacade {
        val facade = mockk<HomeFacade>(relaxed = true)
        every { facade.appState } returns appState
        every { facade.centrifugoConnectionState } returns MutableStateFlow(ConnectionState.DISCONNECTED)
        every { facade.isAccessibilityServiceEnabled } returns MutableStateFlow(false)
        every { facade.liveTransactions } returns MutableStateFlow(emptyMap())
        coEvery { facade.refreshAccessibilityStatus() } returns Unit
        return facade
    }
}
