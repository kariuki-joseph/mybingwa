package com.onebingwa.app.commandcentre.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class CommandsTest {

    @Test
    fun `CommandName create trims and rejects blank`() {
        assertEquals("send_money", CommandName.create("  send_money  ").value)
        assertThrows(IllegalArgumentException::class.java) {
            CommandName.create("   ")
        }
        assertThrows(IllegalArgumentException::class.java) {
            CommandName.create("")
        }
    }

    @Test
    fun `CommandName matches ignore case`() {
        val name = CommandName.create("Send_Money")
        assertTrue(name.matches("send_money"))
        assertTrue(name.matches(CommandName.reconstitute("SEND_MONEY")))
        assertFalse(name.matches("offer.run"))
    }

    @Test
    fun `CommandId create trims and rejects blank`() {
        assertEquals("cmd-1", CommandId.create("  cmd-1  ").value)
        assertThrows(IllegalArgumentException::class.java) {
            CommandId.create("   ")
        }
        assertThrows(IllegalArgumentException::class.java) {
            CommandId.create("")
        }
    }

    @Test
    fun `Command create enforces id and name invariants`() {
        val command = Command.create(
            id = "  abc  ",
            name = "  send_money  ",
            payload = mapOf("amount" to 10),
        )
        assertEquals("abc", command.id.value)
        assertEquals("send_money", command.name.value)

        assertThrows(IllegalArgumentException::class.java) {
            Command.create(id = "", name = "send_money")
        }
        assertThrows(IllegalArgumentException::class.java) {
            Command.create(id = "abc", name = "  ")
        }
    }

    @Test
    fun `Command reconstitute trusts already-valid parts`() {
        val id = CommandId.reconstitute("trusted-id")
        val command = Command.reconstitute(
            id = id,
            name = CommandName.reconstitute("update_device_name"),
        )
        assertEquals("trusted-id", command.id.value)
        assertEquals("update_device_name", command.name.value)
    }

    @Test
    fun `DeviceEvent create keeps id type timestamp and payload`() {
        val event = DeviceEvent.create(
            id = "  evt-1  ",
            type = "  SuccessPatternsChanged  ",
            timestamp = "  2026-10-11T13:00:00.000Z  ",
            payload = emptyMap(),
        )
        assertEquals("evt-1", event.id.value)
        assertEquals("SuccessPatternsChanged", event.type.value)
        assertEquals("2026-10-11T13:00:00.000Z", event.timestamp)
        assertTrue(event.payload.isEmpty())
        assertTrue(event.type.matches("successpatternschanged"))
    }

    @Test
    fun `DeviceEvent rejects a blank id or a non ISO timestamp`() {
        assertThrows(IllegalArgumentException::class.java) {
            DeviceEvent.create(
                id = " ",
                type = "SuccessPatternsChanged",
                timestamp = "2026-10-11T13:00:00.000Z",
            )
        }
        assertThrows(IllegalArgumentException::class.java) {
            DeviceEvent.create(
                id = "evt-1",
                type = "SuccessPatternsChanged",
                timestamp = "yesterday",
            )
        }
    }
}
