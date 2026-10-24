package com.onebingwa.app.kubelet.infrastructure

import android.content.Context
import com.onebingwa.app.transactions.infrastructure.repository.OngoingTransactionsRepositoryImpl
import com.onebingwa.app.applifecycle.domain.interfaces.AppControl
import com.onebingwa.app.domain.enums.AppState
import com.onebingwa.app.domain.enums.TransactionType
import com.onebingwa.app.airtime.domain.AirtimeWallet
import com.onebingwa.app.airtime.domain.repository.BalanceRepository
import com.onebingwa.app.kubelet.application.ports.outbound.NodeCapabilityPort
import com.onebingwa.app.kubelet.domain.AirtimeBalanceDiff
import com.onebingwa.app.kubelet.domain.RunningState
import com.onebingwa.app.testutil.fakes.FakeWorkerCredentialStore
import com.onebingwa.app.testutil.fixtures.CommonFixtures
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AndroidKubeletTest {

    @Test
    fun `snapshot omits airtime until a successful dial and parse`() {
        val balance = mockk<BalanceRepository>()
        every { balance.getAirtimeBalance() } returns "12.50"
        val kubelet = kubelet(balance = balance)

        val report = kubelet.deviceSnapshot()

        assertNull(report.airtimeBalance)
        assertEquals(RunningState.STOPPED, report.runningState)
        coVerify(exactly = 0) { balance.refreshAirtimeBalance() }
        coVerify(exactly = 0) { balance.getAirtimeBalance() }
    }

    @Test
    fun `snapshot reports running state from app control`() {
        val appControl = mockk<AppControl>()
        every { appControl.appState } returns MutableStateFlow(AppState.STATE_RUNNING)
        val kubelet = kubelet(appControl = appControl)

        assertEquals(RunningState.RUNNING, kubelet.deviceSnapshot().runningState)
    }

    @Test
    fun `snapshot reports airtime only after markSynced from a successful parse`() {
        val balance = mockk<BalanceRepository>()
        every { balance.getAirtimeBalance() } returns "12.50"
        val diff = AirtimeBalanceDiff()
        diff.markSynced()
        val kubelet = kubelet(balance = balance, diff = diff)

        val report = kubelet.deviceSnapshot()

        assertEquals(12.5, report.airtimeBalance)
        coVerify(exactly = 0) { balance.refreshAirtimeBalance() }
    }

    @Test
    fun `snapshot reports zero airtime when no joined group has run_ussd`() {
        val balance = mockk<BalanceRepository>()
        every { balance.getAirtimeBalance() } returns "12.50"
        val kubelet = kubelet(balance = balance, capabilities = listOf("send_messages"))

        val report = kubelet.deviceSnapshot()

        assertEquals(0.0, report.airtimeBalance)
        coVerify(exactly = 0) { balance.refreshAirtimeBalance() }
        coVerify(exactly = 0) { balance.getAirtimeBalance() }
    }

    @Test
    fun `does not refresh airtime when no joined group has run_ussd`() = runTest {
        val balance = mockk<BalanceRepository>(relaxed = true)
        every { balance.getAirtimeBalance() } returns "8.00"
        val diff = AirtimeBalanceDiff()
        val kubelet = kubelet(balance = balance, capabilities = listOf("send_messages"), diff = diff)

        assertFalse(kubelet.reconcileAirtime())

        coVerify(exactly = 0) { balance.refreshAirtimeBalance() }
        assertFalse(diff.isInvalidated())
    }

    @Test
    fun `does not refresh airtime when the device has not joined a group`() = runTest {
        val balance = mockk<BalanceRepository>(relaxed = true)
        every { balance.getAirtimeBalance() } returns "12.50"
        val kubelet = kubelet(balance = balance, capabilities = null)

        assertFalse(kubelet.reconcileAirtime())
        assertEquals(0.0, kubelet.deviceSnapshot().airtimeBalance)
        coVerify(exactly = 0) { balance.refreshAirtimeBalance() }
        coVerify(exactly = 0) { balance.getAirtimeBalance() }
    }

    @Test
    fun `does not refresh airtime when the diff is still valid`() = runTest {
        val balance = mockk<BalanceRepository>(relaxed = true)
        every { balance.getAirtimeBalance() } returns "8.00"
        val diff = AirtimeBalanceDiff()
        diff.markSynced()
        val kubelet = kubelet(balance = balance, diff = diff)

        kubelet.reconcileAirtime()

        coVerify(exactly = 0) { balance.refreshAirtimeBalance() }
    }

    @Test
    fun `refreshes airtime when a transaction invalidated the diff`() = runTest {
        val balance = mockk<BalanceRepository>(relaxed = true)
        every { balance.getAirtimeBalance() } returns "8.00"
        coEvery { balance.refreshAirtimeBalance() } returns Unit
        val diff = AirtimeBalanceDiff()
        diff.invalidate()
        val kubelet = kubelet(balance = balance, diff = diff)

        kubelet.reconcileAirtime()

        coVerify(exactly = 1) { balance.refreshAirtimeBalance() }
        assertFalse(diff.isInvalidated())
        assertTrue(diff.mayReportBalance())
        assertEquals(8.0, kubelet.deviceSnapshot().airtimeBalance)
    }

    @Test
    fun `invalidate stops reporting airtime until the next successful parse`() = runTest {
        var stored = "12.50"
        val balance = mockk<BalanceRepository>(relaxed = true)
        every { balance.getAirtimeBalance() } answers { stored }
        coEvery { balance.refreshAirtimeBalance() } answers {
            stored = "5.00"
        }
        val diff = AirtimeBalanceDiff()
        diff.markSynced()
        val kubelet = kubelet(balance = balance, diff = diff)

        assertEquals(12.5, kubelet.deviceSnapshot().airtimeBalance)

        diff.invalidate()
        assertNull(kubelet.deviceSnapshot().airtimeBalance)

        assertTrue(kubelet.reconcileAirtime())
        assertEquals(5.0, kubelet.deviceSnapshot().airtimeBalance)
    }

    @Test
    fun `reconcile does not require a logged-in agent`() = runTest {
        val balance = mockk<BalanceRepository>(relaxed = true)
        every { balance.getAirtimeBalance() } returns "3.00"
        coEvery { balance.refreshAirtimeBalance() } returns Unit
        val kubelet = kubelet(balance = balance)

        assertTrue(kubelet.reconcileAirtime())
        coVerify(exactly = 1) { balance.refreshAirtimeBalance() }
    }

    @Test
    fun `invalidateAirtime marks cache stale without dialing`() = runTest {
        val balance = mockk<BalanceRepository>(relaxed = true)
        every { balance.getAirtimeBalance() } returns "8.00"
        val diff = AirtimeBalanceDiff()
        diff.markSynced()
        val kubelet = kubelet(balance = balance, diff = diff)

        kubelet.invalidateAirtime()

        assertTrue(diff.isInvalidated())
        assertFalse(diff.mayReportBalance())
        coVerify(exactly = 0) { balance.refreshAirtimeBalance() }
    }

    @Test
    fun `manual check-balance invalidates then reconcile refreshes`() = runTest {
        val balance = mockk<BalanceRepository>(relaxed = true)
        every { balance.getAirtimeBalance() } returns "8.00"
        coEvery { balance.refreshAirtimeBalance() } returns Unit
        val diff = AirtimeBalanceDiff()
        diff.markSynced()
        val kubelet = kubelet(balance = balance, diff = diff)

        kubelet.invalidateAirtime()
        assertTrue(kubelet.reconcileAirtime())

        coVerify(exactly = 1) { balance.refreshAirtimeBalance() }
        assertTrue(diff.mayReportBalance())
        assertEquals(8.0, kubelet.deviceSnapshot().airtimeBalance)
    }

    @Test
    fun `failed refresh stays invalidated and a later reconcile can succeed`() = runTest {
        var attempts = 0
        val balance = mockk<BalanceRepository>(relaxed = true)
        every { balance.getAirtimeBalance() } returns "4.00"
        coEvery { balance.refreshAirtimeBalance() } coAnswers {
            attempts += 1
            if (attempts == 1) throw IllegalStateException("timeout")
        }
        val diff = AirtimeBalanceDiff()
        val kubelet = kubelet(balance = balance, diff = diff)

        var thrown: IllegalStateException? = null
        try {
            kubelet.reconcileAirtime()
        } catch (e: IllegalStateException) {
            thrown = e
        }

        assertEquals("timeout", thrown?.message)
        assertTrue(diff.isInvalidated())
        assertFalse(diff.mayReportBalance())

        assertTrue(kubelet.reconcileAirtime())
        assertFalse(diff.isInvalidated())
        assertEquals(2, attempts)
    }

    @Test
    fun `snapshot marks busy from running queued work on that cluster`() {
        val queue = OngoingTransactionsRepositoryImpl()
        queue.add(CommonFixtures.transaction(type = TransactionType.TILL, namespace = "cluster"))
        val appControl = mockk<AppControl>()
        every { appControl.appState } returns MutableStateFlow(AppState.STATE_RUNNING)
        val kubelet = kubelet(appControl = appControl, queue = queue)

        val node = kubelet.nodeSnapshots().single()

        assertTrue(node.busy)
        assertEquals(1.0, node.queuedTransactions, 0.0)
    }

    @Test
    fun `snapshot reports effective capabilities as inherited tokens this device can perform`() {
        val kubelet = kubelet(
            capabilities = listOf("run_ussd", "send_messages"),
            nodeCapabilities = FakeNodeCapabilityPort(
                canRunUssd = true,
                canSendMessages = false,
            ),
        )

        assertEquals(listOf("run_ussd"), kubelet.nodeSnapshots().single().capabilities)
    }

    @Test
    fun `snapshot omits run_ussd when dial or accessibility is missing`() {
        val kubelet = kubelet(
            capabilities = listOf("run_ussd", "send_messages"),
            nodeCapabilities = FakeNodeCapabilityPort(
                canRunUssd = false,
                canSendMessages = true,
            ),
        )

        assertEquals(
            listOf("send_messages"),
            kubelet.nodeSnapshots().single().capabilities,
        )
    }

    @Test
    fun `snapshot attributes queue and busy per cluster membership`() {
        val credentials = FakeWorkerCredentialStore()
        credentials.save("cred-a", "cluster-a", "Crew A", listOf("run_ussd"))
        credentials.save("cred-b", "cluster-b", "Crew B", listOf("send_messages"))
        val queue = OngoingTransactionsRepositoryImpl()
        queue.add(CommonFixtures.transaction(type = TransactionType.TILL).copy(namespace = "cluster-a"))
        val appControl = mockk<AppControl>()
        every { appControl.appState } returns MutableStateFlow(AppState.STATE_RUNNING)
        val kubelet = kubelet(
            appControl = appControl,
            queue = queue,
            credentials = credentials,
            capabilities = null,
        )

        val byCluster = kubelet.nodeSnapshots().associateBy { it.clusterId }

        assertTrue(byCluster.getValue("cluster-a").busy)
        assertEquals(1.0, byCluster.getValue("cluster-a").queuedTransactions, 0.0)
        assertFalse(byCluster.getValue("cluster-b").busy)
        assertEquals(0.0, byCluster.getValue("cluster-b").queuedTransactions, 0.0)
        assertEquals(listOf("run_ussd"), byCluster.getValue("cluster-a").capabilities)
        assertEquals(listOf("send_messages"), byCluster.getValue("cluster-b").capabilities)
    }

    private fun kubelet(
        balance: BalanceRepository = mockk {
            every { getAirtimeBalance() } returns "0.00"
        },
        diff: AirtimeBalanceDiff = AirtimeBalanceDiff(),
        appControl: AppControl = mockk {
            every { this@mockk.appState } returns MutableStateFlow(AppState.STATE_STOPPED)
        },
        queue: OngoingTransactionsRepositoryImpl = OngoingTransactionsRepositoryImpl(),
        capabilities: List<String>? = listOf("run_ussd"),
        nodeCapabilities: NodeCapabilityPort = FakeNodeCapabilityPort(),
        credentials: FakeWorkerCredentialStore = FakeWorkerCredentialStore().also { store ->
            if (capabilities != null) {
                store.save("cred", "cluster", "Crew", capabilities)
            }
        },
    ): AndroidKubelet {
        val context = mockk<Context>(relaxed = true)
        every { context.registerReceiver(null, any()) } returns null
        return AndroidKubelet(
            context = context,
            appControl = appControl,
            ongoingTransactions = queue,
            workerCredentials = credentials,
            airtimeWallet = AirtimeWallet(credentials, balance),
            airtimeDiff = diff,
            nodeCapabilities = nodeCapabilities,
        )
    }

    private class FakeNodeCapabilityPort(
        private val canRunUssd: Boolean = true,
        private val canSendMessages: Boolean = true,
    ) : NodeCapabilityPort {
        override fun canRunUssd(): Boolean = canRunUssd
        override fun canSendMessages(): Boolean = canSendMessages
    }
}
