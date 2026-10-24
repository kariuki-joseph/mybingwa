package com.onebingwa.app.home.viewmodels

import com.onebingwa.app.home.application.HomeFacade
import com.onebingwa.app.centrifugo.domain.model.ConnectionState
import com.onebingwa.app.devices.domain.model.Device
import com.onebingwa.app.devices.application.ports.inbound.DevicesPort
import com.onebingwa.app.domain.enums.AppState
import com.onebingwa.app.domain.enums.TransactionStatus
import com.onebingwa.app.home.viewmodels.HomeViewModel
import com.onebingwa.app.testutil.fakes.FakeWorkerCredentialStore
import com.onebingwa.app.testutil.fixtures.CommonFixtures
import com.onebingwa.app.transactions.application.ports.outbound.ActiveJobLeasePort
import com.onebingwa.app.transactions.domain.model.JobLease
import com.onebingwa.app.transactions.domain.model.Transaction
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
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.util.UUID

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
        val device = Device.create(
            id = "1",
            slug = "otter-7k",
            displayName = "Cedar",
        )
        val devicesPort = mockk<DevicesPort> {
            every { observeCurrentDevice() } returns MutableStateFlow(device)
            every { getCachedCurrentDevice() } returns device
        }
        val viewModel = HomeViewModel(
            homeFacade = homeFacade(),
            devicesPort = devicesPort,
            workerCredentials = credentials,
            activeJobLease = leasePort(),
        )

        credentials.clear()

        assertNotNull(viewModel.currentDevice.value)
        assertEquals("Cedar", viewModel.currentDevice.value?.displayName)
        assertEquals("otter-7k", viewModel.currentDevice.value?.slug)
    }

    @Test
    fun `requiresRunUssd is true only when a joined group has run_ussd`() {
        val credentials = FakeWorkerCredentialStore()
        val devicesPort = mockk<DevicesPort> {
            every { observeCurrentDevice() } returns MutableStateFlow(null)
            every { getCachedCurrentDevice() } returns null
        }
        val viewModel = HomeViewModel(
            homeFacade = homeFacade(),
            devicesPort = devicesPort,
            workerCredentials = credentials,
            activeJobLease = leasePort(),
        )

        assertEquals(false, viewModel.requiresRunUssd.value)
        credentials.save("cred", "cluster-sms", "SMS Crew", listOf("send_messages"))
        assertEquals(false, viewModel.requiresRunUssd.value)
        credentials.save("cred", "cluster-ussd", "USSD Crew", listOf("run_ussd"))
        assertEquals(true, viewModel.requiresRunUssd.value)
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
            activeJobLease = leasePort(),
        )

        assertEquals(AppState.STATE_RUNNING, viewModel.appState.value)
        appState.value = AppState.STATE_PAUSED
        assertEquals(AppState.STATE_PAUSED, viewModel.appState.value)
    }

    @Test
    fun `liveTransactions shows commandId for server jobs and hides system namespace`() {
        val server = CommonFixtures.transaction(
            status = TransactionStatus.SCHEDULED,
            namespace = "cluster-1",
        )
        val system = CommonFixtures.transaction(
            status = TransactionStatus.PROCESSING,
            namespace = "system",
        )
        val liveTransactions = MutableStateFlow<Map<UUID, Transaction>>(
            mapOf(server.id to server, system.id to system),
        )
        val credentials = FakeWorkerCredentialStore()
        val devicesPort = mockk<DevicesPort> {
            every { observeCurrentDevice() } returns MutableStateFlow(null)
            every { getCachedCurrentDevice() } returns null
        }
        val lease = leasePort(
            JobLease.create(
                commandId = "cmd-server-1",
                fencingToken = 2,
                leaseTtlSeconds = 40,
                localTransactionId = server.id,
            ),
        )
        val viewModel = HomeViewModel(
            homeFacade = homeFacade(liveTransactions = liveTransactions),
            devicesPort = devicesPort,
            workerCredentials = credentials,
            activeJobLease = lease,
        )

        val shown = viewModel.liveTransactions.value
        assertEquals(1, shown.size)
        assertEquals("cmd-server-1", shown.single().commandId)
        assertEquals(TransactionStatus.SCHEDULED, shown.single().status)

        liveTransactions.value = mapOf(
            server.id to server.copy(status = TransactionStatus.PROCESSING),
            system.id to system,
        )
        assertEquals(TransactionStatus.PROCESSING, viewModel.liveTransactions.value.single().status)
    }

    @Test
    fun `liveTransactions hides server jobs that have no command lease yet`() {
        val server = CommonFixtures.transaction(namespace = "cluster-1")
        val liveTransactions = MutableStateFlow<Map<UUID, Transaction>>(
            mapOf(server.id to server),
        )
        val credentials = FakeWorkerCredentialStore()
        val devicesPort = mockk<DevicesPort> {
            every { observeCurrentDevice() } returns MutableStateFlow(null)
            every { getCachedCurrentDevice() } returns null
        }
        val viewModel = HomeViewModel(
            homeFacade = homeFacade(liveTransactions = liveTransactions),
            devicesPort = devicesPort,
            workerCredentials = credentials,
            activeJobLease = leasePort(),
        )

        assertTrue(viewModel.liveTransactions.value.isEmpty())
    }

    private fun homeFacade(
        appState: MutableStateFlow<AppState> = MutableStateFlow(AppState.STATE_STOPPED),
        liveTransactions: MutableStateFlow<Map<UUID, Transaction>> = MutableStateFlow(emptyMap()),
    ): HomeFacade {
        val facade = mockk<HomeFacade>(relaxed = true)
        every { facade.appState } returns appState
        every { facade.centrifugoConnectionState } returns MutableStateFlow(ConnectionState.DISCONNECTED)
        every { facade.isAccessibilityServiceEnabled } returns MutableStateFlow(false)
        every { facade.liveTransactions } returns liveTransactions
        coEvery { facade.refreshAccessibilityStatus() } returns Unit
        return facade
    }

    private fun leasePort(active: JobLease? = null): ActiveJobLeasePort {
        val port = mockk<ActiveJobLeasePort>(relaxed = true)
        every { port.active } returns active
        every { port.leaseFor(any()) } answers {
            val id = firstArg<UUID>()
            active?.takeIf { it.localTransactionId == id }
        }
        return port
    }
}
