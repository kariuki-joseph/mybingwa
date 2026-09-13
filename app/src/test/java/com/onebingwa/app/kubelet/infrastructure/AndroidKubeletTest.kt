package com.onebingwa.app.kubelet.infrastructure

import android.content.Context
import com.onebingwa.app.transactions.infrastructure.repository.OngoingTransactionsRepositoryImpl
import com.onebingwa.app.applifecycle.domain.interfaces.AppControl
import com.onebingwa.app.domain.enums.AppState
import com.onebingwa.app.domain.enums.TransactionType
import com.onebingwa.app.airtime.domain.AirtimeWallet
import com.onebingwa.app.airtime.domain.repository.BalanceRepository
import com.onebingwa.app.kubelet.domain.AirtimeBalanceDiff
import com.onebingwa.app.kubelet.domain.KubeletReport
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
import org.junit.Assert.assertTrue
import org.junit.Test

class AndroidKubeletTest {

    @Test
    fun `snapshot reports cached airtime without dialing`() {
        val balance = mockk<BalanceRepository>()
        every { balance.getAirtimeBalance() } returns MutableStateFlow("12.50")
        val kubelet = kubelet(balance = balance)

        val report = kubelet.snapshot()

        assertEquals(12.5, report.metrics[KubeletReport.METRIC_AIRTIME_BALANCE])
        coVerify(exactly = 0) { balance.refreshAirtimeBalance() }
    }

    @Test
    fun `snapshot reports zero airtime when no joined group has run_ussd`() {
        val balance = mockk<BalanceRepository>()
        every { balance.getAirtimeBalance() } returns MutableStateFlow("12.50")
        val kubelet = kubelet(balance = balance, capabilities = listOf("send_messages"))

        val report = kubelet.snapshot()

        assertEquals(0.0, report.metrics[KubeletReport.METRIC_AIRTIME_BALANCE])
        coVerify(exactly = 0) { balance.refreshAirtimeBalance() }
        coVerify(exactly = 0) { balance.getAirtimeBalance() }
    }

    @Test
    fun `does not refresh airtime when no joined group has run_ussd`() = runTest {
        val balance = mockk<BalanceRepository>(relaxed = true)
        every { balance.getAirtimeBalance() } returns MutableStateFlow("8.00")
        val kubelet = kubelet(balance = balance, capabilities = listOf("send_messages"))

        assertFalse(kubelet.reconcileAirtime(force = true))

        coVerify(exactly = 0) { balance.refreshAirtimeBalance() }
    }

    @Test
    fun `does not refresh airtime when the device has not joined a group`() = runTest {
        val balance = mockk<BalanceRepository>(relaxed = true)
        every { balance.getAirtimeBalance() } returns MutableStateFlow("12.50")
        val kubelet = kubelet(balance = balance, capabilities = null)

        assertFalse(kubelet.reconcileAirtime(force = true))
        assertEquals(0.0, kubelet.snapshot().metrics[KubeletReport.METRIC_AIRTIME_BALANCE])
        coVerify(exactly = 0) { balance.refreshAirtimeBalance() }
        coVerify(exactly = 0) { balance.getAirtimeBalance() }
    }

    @Test
    fun `does not refresh airtime when the diff is still valid`() = runTest {
        val balance = mockk<BalanceRepository>(relaxed = true)
        every { balance.getAirtimeBalance() } returns MutableStateFlow("8.00")
        val kubelet = kubelet(balance = balance)

        kubelet.reconcileAirtime()

        coVerify(exactly = 0) { balance.refreshAirtimeBalance() }
    }

    @Test
    fun `refreshes airtime when a transaction invalidated the diff`() = runTest {
        val balance = mockk<BalanceRepository>(relaxed = true)
        every { balance.getAirtimeBalance() } returns MutableStateFlow("8.00")
        coEvery { balance.refreshAirtimeBalance() } returns "5.00"
        val diff = AirtimeBalanceDiff()
        diff.invalidate()
        val kubelet = kubelet(balance = balance, diff = diff)

        kubelet.reconcileAirtime()

        coVerify(exactly = 1) { balance.refreshAirtimeBalance() }
        assertFalse(diff.isInvalidated())
    }

    @Test
    fun `reconcile does not require a logged-in agent`() = runTest {
        val balance = mockk<BalanceRepository>(relaxed = true)
        every { balance.getAirtimeBalance() } returns MutableStateFlow("3.00")
        coEvery { balance.refreshAirtimeBalance() } returns "3.00"
        val kubelet = kubelet(balance = balance)

        assertTrue(kubelet.reconcileAirtime(force = true))
        coVerify(exactly = 1) { balance.refreshAirtimeBalance() }
    }

    @Test
    fun `manual check-balance forces a refresh`() = runTest {
        val balance = mockk<BalanceRepository>(relaxed = true)
        every { balance.getAirtimeBalance() } returns MutableStateFlow("8.00")
        coEvery { balance.refreshAirtimeBalance() } returns "8.00"
        val kubelet = kubelet(balance = balance)

        kubelet.reconcileAirtime(force = true)

        coVerify(exactly = 1) { balance.refreshAirtimeBalance() }
    }

    @Test
    fun `snapshot marks busy from running queued work`() {
        val queue = OngoingTransactionsRepositoryImpl()
        queue.add(CommonFixtures.transaction(type = TransactionType.TILL))
        val appControl = mockk<AppControl>()
        every { appControl.appState } returns MutableStateFlow(AppState.STATE_RUNNING)
        val kubelet = kubelet(appControl = appControl, queue = queue)

        val report = kubelet.snapshot()

        assertTrue(report.busy)
        assertEquals(1.0, report.metrics[KubeletReport.METRIC_QUEUED_TRANSACTIONS])
    }

    private fun kubelet(
        balance: BalanceRepository = mockk {
            every { getAirtimeBalance() } returns MutableStateFlow("0.00")
        },
        diff: AirtimeBalanceDiff = AirtimeBalanceDiff(),
        appControl: AppControl = mockk {
            every { this@mockk.appState } returns MutableStateFlow(AppState.STATE_STOPPED)
        },
        queue: OngoingTransactionsRepositoryImpl = OngoingTransactionsRepositoryImpl(),
        capabilities: List<String>? = listOf("run_ussd"),
    ): AndroidKubelet {
        val context = mockk<Context>(relaxed = true)
        every { context.registerReceiver(null, any()) } returns null
        val credentials = FakeWorkerCredentialStore()
        if (capabilities != null) {
            credentials.save("cred", "cluster", "Crew", capabilities)
        }
        return AndroidKubelet(
            context = context,
            appControl = appControl,
            ongoingTransactions = queue,
            workerCredentials = credentials,
            airtimeWallet = AirtimeWallet(credentials, balance),
            airtimeDiff = diff,
        )
    }
}
