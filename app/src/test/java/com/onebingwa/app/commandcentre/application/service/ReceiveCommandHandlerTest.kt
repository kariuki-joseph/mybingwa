package com.onebingwa.app.commandcentre.application.service

import com.onebingwa.app.commandcentre.application.ports.outbound.CommandAckPort
import com.onebingwa.app.commandcentre.domain.handler.PrioritizedCommandHandler
import com.onebingwa.app.commandcentre.domain.model.AckPolicy
import com.onebingwa.app.commandcentre.domain.model.Command
import com.onebingwa.app.commandcentre.domain.model.CommandContext
import com.onebingwa.app.commandcentre.domain.model.CommandId
import com.onebingwa.app.commandcentre.domain.model.CommandName
import com.onebingwa.app.offers.application.ports.outbound.OfferRunPort
import com.onebingwa.app.offers.infrastructure.adapters.inbound.websocket.OfferRunCommandHandler
import io.github.centrifugal.centrifuge.ReplyError
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ReceiveCommandHandlerTest {

    @Test
    fun `OnReceipt acks before applying the handler`() = runTest {
        val events = mutableListOf<String>()
        val ackPort = RecordingAckPort { events += "ack" }
        val handler = RecordingHandler(
            commandName = "send_money",
            ackPolicy = AckPolicy.OnReceipt,
            onHandle = { events += "handle" },
        )

        ReceiveCommandHandler(setOf(handler), ackPort)
            .execute(command(name = "send_money"))

        assertEquals(listOf("ack", "handle"), events)
        assertEquals("send_money", handler.handled?.command?.value)
    }

    @Test
    fun `AfterApply acks only after the handler succeeds`() = runTest {
        val events = mutableListOf<String>()
        val ackPort = RecordingAckPort { events += "ack" }
        val handler = RecordingHandler(
            commandName = "update_device_name",
            ackPolicy = AckPolicy.AfterApply,
            onHandle = { events += "handle" },
        )

        ReceiveCommandHandler(setOf(handler), ackPort)
            .execute(command(id = "cmd-apply", name = "update_device_name"))

        assertEquals(listOf("handle", "ack"), events)
        assertEquals(listOf("cmd-apply"), ackPort.acked)
    }

    @Test
    fun `AfterApply does not ack when the handler throws`() = runTest {
        val ackPort = RecordingAckPort()
        val handler = RecordingHandler(
            commandName = "update_device_name",
            ackPolicy = AckPolicy.AfterApply,
            onHandle = { error("apply failed") },
        )

        ReceiveCommandHandler(setOf(handler), ackPort)
            .execute(command(name = "update_device_name"))

        assertEquals(emptyList<String>(), ackPort.acked)
    }

    @Test
    fun `OnReceipt still acks when the handler throws`() = runTest {
        val ackPort = RecordingAckPort()
        val handler = RecordingHandler(
            commandName = "send_money",
            ackPolicy = AckPolicy.OnReceipt,
            onHandle = { error("apply failed") },
        )

        ReceiveCommandHandler(setOf(handler), ackPort)
            .execute(command(id = "cmd-receipt", name = "send_money"))

        assertEquals(listOf("cmd-receipt"), ackPort.acked)
    }

    @Test
    fun `unknown command acks on receipt and does not apply any handler`() = runTest {
        val ackPort = RecordingAckPort()
        val handler = RecordingHandler(commandName = "send_money")

        ReceiveCommandHandler(setOf(handler), ackPort)
            .execute(command(id = "cmd-unknown", name = "not_a_command"))

        assertNull(handler.handled)
        assertEquals(listOf("cmd-unknown"), ackPort.acked)
    }

    @Test
    fun `selects the highest-priority matching handler`() = runTest {
        val low = RecordingHandler(commandName = "send_money", priority = 10)
        val high = RecordingHandler(commandName = "send_money", priority = 90)

        ReceiveCommandHandler(setOf(low, high), RecordingAckPort())
            .execute(command(name = "send_money"))

        assertEquals("send_money", high.handled?.command?.value)
        assertNull(low.handled)
    }

    @Test
    fun `ack failure does not prevent applying an OnReceipt command`() = runTest {
        val ackPort = RecordingAckPort(fail = true)
        val handler = RecordingHandler(commandName = "send_money")

        ReceiveCommandHandler(setOf(handler), ackPort)
            .execute(command(name = "send_money"))

        assertEquals("send_money", handler.handled?.command?.value)
        assertEquals(emptyList<String>(), ackPort.acked)
    }

    @Test
    fun `ReplyError from ack does not prevent applying an OnReceipt command`() = runTest {
        val ackPort = object : CommandAckPort {
            override suspend fun ack(commandId: CommandId) {
                throw ReplyError(108, "Unknown command", false)
            }
        }
        val handler = RecordingHandler(commandName = "send_money")

        ReceiveCommandHandler(setOf(handler), ackPort)
            .execute(command(name = "send_money"))

        assertEquals("send_money", handler.handled?.command?.value)
    }

    @Test
    fun `offer run still executes when Centrifugo RPC ack is unknown command`() = runTest {
        val offerRunPort = mockk<OfferRunPort>(relaxed = true)
        val ackPort = object : CommandAckPort {
            override suspend fun ack(commandId: CommandId) {
                throw ReplyError(108, "Unknown command", false)
            }
        }

        ReceiveCommandHandler(setOf(OfferRunCommandHandler(offerRunPort)), ackPort)
            .execute(
                Command.create(
                    id = "cmd-offer",
                    name = "offer.run",
                    payload = mapOf(
                        "offer_code" to "ocr",
                        "phone_numbers" to listOf("0712345678"),
                        "amount" to 50,
                        "cluster_id" to "cluster-1",
                    ),
                ),
            )

        coVerify(exactly = 1) {
            offerRunPort.run(
                offerCode = "ocr",
                phoneNumbers = listOf("0712345678"),
                amount = 50,
                namespace = "cluster-1",
                commandId = "cmd-offer",
            )
        }
    }

    @Test
    fun `skips ack when command_id is blank and still applies handler`() = runTest {
        val ackPort = RecordingAckPort()
        val handler = RecordingHandler(commandName = "offer.run")

        ReceiveCommandHandler(setOf(handler), ackPort)
            .execute(
                Command.reconstitute(
                    id = CommandId.reconstitute(""),
                    name = CommandName.reconstitute("offer.run"),
                ),
            )

        assertEquals("offer.run", handler.handled?.command?.value)
        assertEquals(emptyList<String>(), ackPort.acked)
    }

    @Test
    fun `duplicate command_id from FCM and websocket applies once`() = runTest {
        val handler = RecordingHandler(commandName = "offers.sync")
        val ackPort = RecordingAckPort()
        val receiver = ReceiveCommandHandler(setOf(handler), ackPort)
        val first = command(id = "cmd-sync", name = "offers.sync")
        val duplicate = command(id = "cmd-sync", name = "offers.sync")

        receiver.execute(first)
        receiver.execute(duplicate)

        assertEquals(1, handler.handleCount)
        assertEquals(listOf("cmd-sync", "cmd-sync"), ackPort.acked)
    }

    private fun command(
        id: String = "cmd-1",
        name: String = "send_money",
    ): Command = Command.create(id = id, name = name, payload = mapOf("phone" to "2547"))

    private class RecordingAckPort(
        private val fail: Boolean = false,
        private val onAck: () -> Unit = {},
    ) : CommandAckPort {
        val acked = mutableListOf<String>()

        override suspend fun ack(commandId: CommandId) {
            if (fail) throw RuntimeException("ack down")
            onAck()
            acked += commandId.value
        }
    }

    private class RecordingHandler(
        commandName: String,
        override val priority: Int = 50,
        override val ackPolicy: AckPolicy = AckPolicy.OnReceipt,
        private val onHandle: suspend (CommandContext) -> Unit = {},
    ) : PrioritizedCommandHandler {
        override val commandName: CommandName = CommandName.reconstitute(commandName)
        var handled: CommandContext? = null
            private set
        var handleCount: Int = 0
            private set

        override suspend fun handle(context: CommandContext) {
            handled = context
            handleCount += 1
            onHandle(context)
        }
    }
}
