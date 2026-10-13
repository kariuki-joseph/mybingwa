package com.onebingwa.app.commandcentre.application.service

import com.onebingwa.app.commandcentre.application.ports.outbound.EventAckPort
import com.onebingwa.app.commandcentre.domain.handler.PrioritizedEventHandler
import com.onebingwa.app.commandcentre.domain.model.DeviceEvent
import com.onebingwa.app.commandcentre.domain.model.EventId
import com.onebingwa.app.commandcentre.domain.model.EventType
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ReceiveEventHandlerTest {

    @Test
    fun `dispatches by type and acks id after the handler applies`() = runTest {
        val events = mutableListOf<String>()
        val ackPort = RecordingAckPort { events += "ack" }
        val handler = RecordingHandler(type = "SuccessPatternsChanged") {
            events += "handle"
        }

        ReceiveEventHandler(setOf(handler), ackPort).execute(successPatternsChanged("evt-1"))

        assertEquals(listOf("handle", "ack"), events)
        assertEquals(listOf("evt-1"), ackPort.acked)
        assertEquals("SuccessPatternsChanged", handler.handled?.type?.value)
        assertEquals("evt-1", handler.handled?.id?.value)
    }

    @Test
    fun `does not ack when the handler throws`() = runTest {
        val ackPort = RecordingAckPort()
        val handler = RecordingHandler(type = "SuccessPatternsChanged") {
            error("reconcile failed")
        }

        ReceiveEventHandler(setOf(handler), ackPort).execute(successPatternsChanged())

        assertEquals(emptyList<String>(), ackPort.acked)
    }

    @Test
    fun `unknown type is not acked`() = runTest {
        val ackPort = RecordingAckPort()
        val handler = RecordingHandler(type = "SuccessPatternsChanged")

        ReceiveEventHandler(setOf(handler), ackPort).execute(
            DeviceEvent.create(
                id = "evt-other",
                type = "SomethingElse",
                timestamp = "2026-10-11T13:00:00.000Z",
            ),
        )

        assertNull(handler.handled)
        assertEquals(emptyList<String>(), ackPort.acked)
    }

    @Test
    fun `duplicate id is acked and applied once`() = runTest {
        val ackPort = RecordingAckPort()
        val handler = RecordingHandler(type = "SuccessPatternsChanged")
        val receiver = ReceiveEventHandler(setOf(handler), ackPort)

        receiver.execute(successPatternsChanged("evt-1"))
        receiver.execute(successPatternsChanged("evt-1"))

        assertEquals(1, handler.handleCount)
        assertEquals(listOf("evt-1", "evt-1"), ackPort.acked)
    }

    @Test
    fun `selects the highest-priority handler for the type`() = runTest {
        val low = RecordingHandler(type = "SuccessPatternsChanged", priority = 10)
        val high = RecordingHandler(type = "SuccessPatternsChanged", priority = 90)

        ReceiveEventHandler(setOf(low, high), RecordingAckPort())
            .execute(successPatternsChanged())

        assertEquals(1, high.handleCount)
        assertEquals(0, low.handleCount)
    }

    private fun successPatternsChanged(id: String = "evt-1"): DeviceEvent = DeviceEvent.create(
        id = id,
        type = "SuccessPatternsChanged",
        timestamp = "2026-10-11T13:00:00.000Z",
    )

    private class RecordingAckPort(
        private val onAck: () -> Unit = {},
    ) : EventAckPort {
        val acked = mutableListOf<String>()

        override suspend fun ack(id: EventId) {
            onAck()
            acked += id.value
        }
    }

    private class RecordingHandler(
        type: String,
        override val priority: Int = 50,
        private val onHandle: suspend (DeviceEvent) -> Unit = {},
    ) : PrioritizedEventHandler {
        override val eventType: EventType = EventType.create(type)
        var handled: DeviceEvent? = null
            private set
        var handleCount: Int = 0
            private set

        override suspend fun handle(event: DeviceEvent) {
            handled = event
            handleCount += 1
            onHandle(event)
        }
    }
}
