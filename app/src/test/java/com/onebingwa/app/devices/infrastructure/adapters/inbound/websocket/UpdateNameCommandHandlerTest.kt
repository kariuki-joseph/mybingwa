package com.onebingwa.app.devices.infrastructure.adapters.inbound.websocket

import com.onebingwa.app.commandcentre.domain.model.AckPolicy
import com.onebingwa.app.commandcentre.domain.model.CommandContext
import com.onebingwa.app.commandcentre.domain.model.CommandName
import com.onebingwa.app.devices.application.ports.inbound.DevicesPort
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

class UpdateNameCommandHandlerTest {

    private val devicesPort = mockk<DevicesPort>(relaxed = true)
    private val handler = UpdateNameCommandHandler(devicesPort)

    @Test
    fun `handles update_device_name command and acks after apply`() = runTest {
        val context = context(command = "update_device_name")

        assertEquals(AckPolicy.AfterApply, handler.ackPolicy)
        assertTrue(handler.canHandle(context))
        assertFalse(handler.canHandle(context.copy(command = CommandName.reconstitute("update_name"))))
        assertFalse(handler.canHandle(context.copy(command = CommandName.reconstitute("offers.sync"))))
    }

    @Test
    fun `applies assigned name from payload name only`() = runTest {
        val context = context(name = "Cedar")

        handler.handle(context)

        coVerify(exactly = 1) { devicesPort.applyAssignedName("Cedar") }
    }

    @Test
    fun `does not apply when name is missing`() = runTest {
        val context = context(name = null)

        try {
            handler.handle(context)
            fail("expected IllegalArgumentException")
        } catch (_: IllegalArgumentException) {
        }

        coVerify(exactly = 0) { devicesPort.applyAssignedName(any()) }
    }

    private fun context(
        command: String = "update_device_name",
        name: String? = "Cedar",
    ): CommandContext {
        val payload = buildMap<String, Any?> {
            if (name != null) put("display_name", name)
        }
        return CommandContext(
            command = CommandName.reconstitute(command),
            payload = payload,
        )
    }
}
