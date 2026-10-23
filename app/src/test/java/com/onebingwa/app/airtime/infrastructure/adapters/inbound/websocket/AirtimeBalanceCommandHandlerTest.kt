package com.onebingwa.app.airtime.infrastructure.adapters.inbound.websocket

import com.onebingwa.app.commandcentre.domain.model.CommandContext
import com.onebingwa.app.commandcentre.domain.model.CommandName
import com.onebingwa.app.kubelet.domain.Kubelet
import io.mockk.coVerify
import io.mockk.mockk
import io.mockk.verify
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
            command = CommandName.reconstitute("airtime.balance"),
            payload = emptyMap(),
        )

        assertTrue(handler.canHandle(context))
        assertFalse(handler.canHandle(context.copy(command = CommandName.reconstitute("offers.sync"))))
    }

    @Test
    fun `invalidates airtime without reconciling`() = runTest {
        val context = CommandContext(
            command = CommandName.reconstitute("airtime.balance"),
            payload = emptyMap(),
        )

        handler.handle(context)

        verify(exactly = 1) { kubelet.invalidateAirtime() }
        coVerify(exactly = 0) { kubelet.reconcileAirtime() }
    }
}
