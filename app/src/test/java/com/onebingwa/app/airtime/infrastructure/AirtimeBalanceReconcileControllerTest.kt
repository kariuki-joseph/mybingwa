package com.onebingwa.app.airtime.infrastructure

import com.onebingwa.app.centrifugo.application.ports.inbound.CentrifugoPort
import com.onebingwa.app.centrifugo.domain.model.ConnectionState
import com.onebingwa.app.kubelet.domain.Kubelet
import com.onebingwa.app.worker.application.ports.outbound.WorkerCredentialPort
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class AirtimeBalanceReconcileControllerTest {

    @Test
    fun `does not refresh until connected with a worker credential`() = runTest {
        val kubelet = mockk<Kubelet>()
        val connection = MutableStateFlow(ConnectionState.DISCONNECTED)
        val hasCredential = MutableStateFlow(false)
        start(kubelet, connection, hasCredential)

        advanceTimeBy(10_000)
        runCurrent()
        coVerify(exactly = 0) { kubelet.reconcileAirtime() }

        connection.value = ConnectionState.CONNECTED
        advanceTimeBy(2_000)
        runCurrent()
        coVerify(exactly = 0) { kubelet.reconcileAirtime() }

        hasCredential.value = true
        coEvery { kubelet.reconcileAirtime() } returns true
        advanceTimeBy(2_000)
        runCurrent()
        coVerify(exactly = 1) { kubelet.reconcileAirtime() }
    }

    @Test
    fun `polls every 2 seconds while refresh succeeds`() = runTest {
        val kubelet = mockk<Kubelet>()
        var calls = 0
        coEvery { kubelet.reconcileAirtime() } coAnswers {
            calls += 1
            true
        }
        start(kubelet)

        runCurrent()
        assertEquals(1, calls)

        advanceTimeBy(2_000)
        runCurrent()
        assertEquals(2, calls)

        advanceTimeBy(2_000)
        runCurrent()
        assertEquals(3, calls)
    }

    @Test
    fun `failed refresh backs off exponentially up to 10 minutes`() = runTest {
        val kubelet = mockk<Kubelet>()
        var calls = 0
        coEvery { kubelet.reconcileAirtime() } coAnswers {
            calls += 1
            error("refresh failed")
        }
        start(kubelet)

        val waits = listOf(
            2_000L,
            4_000L,
            8_000L,
            16_000L,
            32_000L,
            64_000L,
            128_000L,
            256_000L,
            512_000L,
            600_000L,
            600_000L,
        )
        var expectedCalls = 1
        runCurrent()
        assertEquals(expectedCalls, calls)

        for (wait in waits) {
            advanceTimeBy(wait - 1)
            runCurrent()
            assertEquals(expectedCalls, calls)
            advanceTimeBy(1)
            runCurrent()
            expectedCalls += 1
            assertEquals(expectedCalls, calls)
        }
    }

    @Test
    fun `successful refresh resets the backoff`() = runTest {
        val kubelet = mockk<Kubelet>()
        var calls = 0
        coEvery { kubelet.reconcileAirtime() } coAnswers {
            calls += 1
            if (calls == 2) true else error("refresh failed")
        }
        start(kubelet)

        runCurrent()
        advanceTimeBy(2_000)
        runCurrent()
        assertEquals(2, calls)

        advanceTimeBy(2_000)
        runCurrent()
        assertEquals(3, calls)

        advanceTimeBy(2_000)
        runCurrent()
        assertEquals(4, calls)
    }

    @Test
    fun `reconcile without a refresh does not reset the backoff`() = runTest {
        val kubelet = mockk<Kubelet>()
        var calls = 0
        coEvery { kubelet.reconcileAirtime() } coAnswers {
            calls += 1
            when (calls) {
                1 -> error("refresh failed")
                2 -> false
                else -> error("refresh failed")
            }
        }
        start(kubelet)

        runCurrent()
        advanceTimeBy(2_000)
        runCurrent()
        assertEquals(2, calls)

        advanceTimeBy(2_000)
        runCurrent()
        assertEquals(3, calls)

        advanceTimeBy(2_000)
        runCurrent()
        assertEquals(3, calls)

        advanceTimeBy(2_000)
        runCurrent()
        assertEquals(4, calls)
    }

    private fun TestScope.start(
        kubelet: Kubelet,
        connection: MutableStateFlow<ConnectionState> = MutableStateFlow(ConnectionState.CONNECTED),
        hasCredential: MutableStateFlow<Boolean> = MutableStateFlow(true),
    ) {
        val centrifugo = mockk<CentrifugoPort>()
        every { centrifugo.connectionState } returns connection
        val credentials = mockk<WorkerCredentialPort>()
        every { credentials.hasWorkerCredential() } answers { hasCredential.value }
        AirtimeBalanceReconcileController(kubelet, credentials, centrifugo).start(backgroundScope)
    }
}
