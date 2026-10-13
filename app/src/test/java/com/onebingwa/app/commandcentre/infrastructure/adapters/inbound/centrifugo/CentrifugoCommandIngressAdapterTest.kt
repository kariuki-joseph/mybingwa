package com.onebingwa.app.commandcentre.infrastructure.adapters.inbound.centrifugo

import com.google.gson.Gson
import com.onebingwa.app.commandcentre.application.ports.inbound.ReceiveCommand
import com.onebingwa.app.commandcentre.application.ports.inbound.ReceiveEvent
import com.onebingwa.app.commandcentre.domain.model.Command
import com.onebingwa.app.commandcentre.domain.model.DeviceEvent
import io.mockk.coVerify
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CentrifugoCommandIngressAdapterTest {

    private val receiveCommand = mockk<ReceiveCommand>(relaxed = true)
    private val receiveEvent = mockk<ReceiveEvent>(relaxed = true)
    private val adapter = CentrifugoCommandIngressAdapter(receiveCommand, receiveEvent, Gson())

    @Test
    fun `dispatches offer run publication to ReceiveCommand`() = runTest {
        adapter.onPublication(
            "device:abc",
            """
            {
              "command_id": "cmd-1",
              "command": "offer.run",
              "payload": {
                "offer_code": "ocr",
                "phone_numbers": ["0712345678"],
                "amount": 50,
                "cluster_id": "cluster-1"
              }
            }
            """.trimIndent(),
        )

        val captured = slot<Command>()
        coVerify(exactly = 1) { receiveCommand.execute(capture(captured)) }
        val command = captured.captured
        assertEquals("cmd-1", command.id.value)
        assertEquals("offer.run", command.name.value)
        assertEquals("ocr", command.payload["offer_code"])
        assertEquals("cluster-1", command.payload["cluster_id"])
        @Suppress("UNCHECKED_CAST")
        assertEquals(listOf("0712345678"), command.payload["phone_numbers"] as List<String>)
    }

    @Test
    fun `dispatches offer run even without command_id`() = runTest {
        adapter.onPublication(
            "device:abc",
            """
            {
              "command": "offer.run",
              "payload": {
                "offer_code": "ocr",
                "phone_numbers": ["0712345678"],
                "cluster_id": "cluster-1"
              }
            }
            """.trimIndent(),
        )

        val captured = slot<Command>()
        coVerify(exactly = 1) { receiveCommand.execute(capture(captured)) }
        assertTrue(captured.captured.id.value.isBlank())
        assertEquals("offer.run", captured.captured.name.value)
    }

    @Test
    fun `reads camelCase commandId from the envelope`() = runTest {
        adapter.onPublication(
            "device:abc",
            """{"commandId":"cmd-camel","command":"offer.run","payload":{"offer_code":"ocr"}}""",
        )

        val captured = slot<Command>()
        coVerify(exactly = 1) { receiveCommand.execute(capture(captured)) }
        assertEquals("cmd-camel", captured.captured.id.value)
    }

    @Test
    fun `ignores publication without command name`() = runTest {
        adapter.onPublication("device:abc", """{"payload":{"offer_code":"ocr"}}""")

        coVerify(exactly = 0) { receiveCommand.execute(any()) }
        coVerify(exactly = 0) { receiveEvent.execute(any()) }
    }

    @Test
    fun `dispatches SuccessPatternsChanged from the event envelope`() = runTest {
        adapter.onPublication(
            "device:abc",
            """
            {
              "id": "evt-1",
              "type": "SuccessPatternsChanged",
              "timestamp": "2026-10-11T13:00:00.000Z",
              "payload": {}
            }
            """.trimIndent(),
        )

        val captured = slot<DeviceEvent>()
        coVerify(exactly = 0) { receiveCommand.execute(any()) }
        coVerify(exactly = 1) { receiveEvent.execute(capture(captured)) }
        assertEquals("evt-1", captured.captured.id.value)
        assertEquals("SuccessPatternsChanged", captured.captured.type.value)
        assertEquals("2026-10-11T13:00:00.000Z", captured.captured.timestamp)
        assertTrue(captured.captured.payload.isEmpty())
    }

    @Test
    fun `dispatches empty WorkAvailable nudge as an event`() = runTest {
        adapter.onPublication(
            "device:abc",
            """
            {
              "id": "evt-work",
              "type": "WorkAvailable",
              "timestamp": "2026-10-11T13:00:00.000Z",
              "payload": {}
            }
            """.trimIndent(),
        )

        val captured = slot<DeviceEvent>()
        coVerify(exactly = 0) { receiveCommand.execute(any()) }
        coVerify(exactly = 1) { receiveEvent.execute(capture(captured)) }
        assertEquals("evt-work", captured.captured.id.value)
        assertEquals("WorkAvailable", captured.captured.type.value)
        assertTrue(captured.captured.payload.isEmpty())
    }

    @Test
    fun `keeps an imperative command when command is present even if type matches an event`() = runTest {
        adapter.onPublication(
            "device:abc",
            """
            {
              "command_id": "cmd-1",
              "command": "SuccessPatternsChanged",
              "id": "evt-1",
              "type": "SuccessPatternsChanged",
              "timestamp": "2026-10-11T13:00:00.000Z",
              "payload": {}
            }
            """.trimIndent(),
        )

        val captured = slot<Command>()
        coVerify(exactly = 1) { receiveCommand.execute(capture(captured)) }
        coVerify(exactly = 0) { receiveEvent.execute(any()) }
        assertEquals("cmd-1", captured.captured.id.value)
        assertEquals("SuccessPatternsChanged", captured.captured.name.value)
    }

    @Test
    fun `ignores an event that has no timestamp`() = runTest {
        adapter.onPublication(
            "device:abc",
            """{"id":"evt-1","type":"SuccessPatternsChanged","payload":{}}""",
        )

        coVerify(exactly = 0) { receiveCommand.execute(any()) }
        coVerify(exactly = 0) { receiveEvent.execute(any()) }
    }

    @Test
    fun `ignores an event that has no id`() = runTest {
        adapter.onPublication(
            "device:abc",
            """{"type":"SuccessPatternsChanged","timestamp":"2026-10-11T13:00:00.000Z","payload":{}}""",
        )

        coVerify(exactly = 0) { receiveCommand.execute(any()) }
        coVerify(exactly = 0) { receiveEvent.execute(any()) }
    }
}
