package com.onebingwa.app.transactions.infrastructure.adapters.inbound.websocket

import com.onebingwa.app.commandcentre.domain.model.CommandContext
import com.onebingwa.app.commandcentre.domain.model.CommandName
import com.onebingwa.app.transactions.application.ports.outbound.UssdDialPort
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class UssdRunCommandHandlerTest {

    private val ussdDialPort = mockk<UssdDialPort>(relaxed = true)
    private val handler = UssdRunCommandHandler(ussdDialPort)

    @Test
    fun `handles ussd run command`() = runTest {
        val context = context(command = "ussd.run")

        assertTrue(handler.canHandle(context))
        assertFalse(handler.canHandle(context.copy(command = CommandName.reconstitute("ussd"))))
        assertFalse(handler.canHandle(context.copy(command = CommandName.reconstitute("offer.run"))))
    }

    @Test
    fun `dials ussd from backend payload`() = runTest {
        val context = context(ussd = "*144#")

        handler.handle(context)

        coVerify(exactly = 1) { ussdDialPort.dial("*144#", null) }
    }

    @Test
    fun `passes sim slot when payload includes a valid slot`() = runTest {
        val context = context(ussd = "*123#", simSlot = 2)

        handler.handle(context)

        coVerify(exactly = 1) { ussdDialPort.dial("*123#", 2) }
    }

    @Test
    fun `ignores invalid sim slot and uses configured sim`() = runTest {
        val context = context(ussd = "*123#", simSlot = 3)

        handler.handle(context)

        coVerify(exactly = 1) { ussdDialPort.dial("*123#", null) }
    }

    @Test
    fun `does not dial when ussd is missing`() = runTest {
        val context = context(ussd = null)

        handler.handle(context)

        coVerify(exactly = 0) { ussdDialPort.dial(any(), any()) }
    }

    private fun context(
        command: String = "ussd.run",
        ussd: String? = "*144#",
        simSlot: Int? = null,
    ): CommandContext {
        val payload = buildMap<String, Any?> {
            if (ussd != null) put("ussd", ussd)
            if (simSlot != null) put("sim_slot", simSlot)
        }
        return CommandContext(
            command = CommandName.reconstitute(command),
            payload = payload,
        )
    }
}
