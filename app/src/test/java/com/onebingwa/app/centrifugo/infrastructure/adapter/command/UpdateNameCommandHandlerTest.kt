package com.onebingwa.app.centrifugo.infrastructure.adapter.command

import com.google.gson.JsonObject
import com.onebingwa.app.centrifugo.domain.model.CommandContext
import com.onebingwa.app.ports.inbound.DevicesPort
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

class UpdateNameCommandHandlerTest {

    private val devicesPort = mockk<DevicesPort>(relaxed = true)
    private val handler = UpdateNameCommandHandler(devicesPort)

    @Test
    fun `handles update_device_name command`() = runTest {
        val context = context(command = "update_device_name")

        assertTrue(handler.canHandle(context))
        assertFalse(handler.canHandle(context.copy(command = "update_name")))
        assertFalse(handler.canHandle(context.copy(command = "offers.sync")))
    }

    @Test
    fun `applies assigned name from data name only`() = runTest {
        val context = context(displayName = "Cedar")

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
        val data = JsonObject().apply {
            if (name != null) addProperty("display_name", name)
        }
        return CommandContext(
            channel = "device:otter-7k",
            command = command,
            data = data,
            rawJson = data.toString(),
        )
    }
}
