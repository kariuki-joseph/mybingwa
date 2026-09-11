package com.onebingwa.app.centrifugo.infrastructure.adapter.command

import com.google.gson.JsonObject
import com.onebingwa.app.centrifugo.domain.model.CommandContext
import com.onebingwa.app.kubelet.domain.Kubelet
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AirtimeBalanceCommandHandlerTest {

    private val kubelet = mockk<Kubelet>(relaxed = true)
    private val handler = AirtimeBalanceCommandHandler(kubelet)

    @Test
    fun `handles airtime balance command`() = runTest {
        val context = CommandContext(
            channel = "device:otter-7k",
            command = "airtime.balance",
            data = JsonObject(),
            rawJson = "{}",
        )

        assertTrue(handler.canHandle(context))
        assertFalse(handler.canHandle(context.copy(command = "offers.sync")))
    }

    @Test
    fun `forces airtime reconcile`() = runTest {
        val context = CommandContext(
            channel = "device:otter-7k",
            command = "airtime.balance",
            data = JsonObject(),
            rawJson = "{}",
        )

        handler.handle(context)

        coVerify(exactly = 1) { kubelet.reconcileAirtime(force = true) }
    }
}
