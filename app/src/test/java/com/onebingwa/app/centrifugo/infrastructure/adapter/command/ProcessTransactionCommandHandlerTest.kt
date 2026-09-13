package com.onebingwa.app.centrifugo.infrastructure.adapter.command

import com.google.gson.JsonObject
import com.onebingwa.app.centrifugo.domain.model.CommandContext
import com.onebingwa.app.sms.domain.dispatcher.SmsDispatcher
import com.onebingwa.app.sms.domain.fingerprinting.SmsFingerprintGenerator
import com.onebingwa.app.sms.domain.model.SmsContext
import com.onebingwa.app.sms.domain.model.SmsSender
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ProcessTransactionCommandHandlerTest {

    private val smsDispatcher = mockk<SmsDispatcher>(relaxed = true)
    private val fingerprints = mockk<SmsFingerprintGenerator>(relaxed = true)
    private val handler = ProcessTransactionCommandHandler(smsDispatcher, fingerprints)

    @Test
    fun `handles process_transaction command`() = runTest {
        val context = context()

        assertTrue(handler.canHandle(context))
        assertTrue(!handler.canHandle(context.copy(command = "send_money")))
    }

    @Test
    fun `dispatches relayed SMS with namespace so selling price matching is namespace-scoped`() = runTest {
        every { fingerprints.forMessage(any(), any(), any()) } returns "fp-1"
        val context = context(
            message = "UI3FF5AWDO Confirmed. Ksh6.00 received from 254712345678 JANE DOE.",
            namespace = "group-till",
        )

        handler.handle(context)

        val captured = slot<SmsContext>()
        coVerify(exactly = 1) { smsDispatcher.dispatch(capture(captured)) }
        assertEquals(
            "UI3FF5AWDO Confirmed. Ksh6.00 received from 254712345678 JANE DOE.",
            captured.captured.message,
        )
        assertEquals(SmsSender.HYBRID_CONNECT, captured.captured.sender)
        assertEquals("group-till", captured.captured.namespace)
        assertEquals("fp-1", captured.captured.fingerprint)
    }

    @Test
    fun `ignores legacy group_id and cluster_id fields`() = runTest {
        every { fingerprints.forMessage(any(), any(), any()) } returns "fp-2"
        val data = JsonObject().apply {
            addProperty("message", "UI3FF5AWDO Confirmed. Ksh6.00 received from 2547.")
            addProperty("group_id", "group-till")
            addProperty("cluster_id", "group-till")
        }
        val context = CommandContext(
            channel = "device:bison-j3",
            command = "process_transaction",
            data = data,
            rawJson = data.toString(),
        )

        handler.handle(context)

        val captured = slot<SmsContext>()
        coVerify(exactly = 1) { smsDispatcher.dispatch(capture(captured)) }
        assertNull(captured.captured.namespace)
    }

    private fun context(
        command: String = "process_transaction",
        message: String? = "UI3FF5AWDO Confirmed. Ksh6.00 received from 2547.",
        namespace: String? = "group-till",
    ): CommandContext {
        val data = JsonObject().apply {
            if (message != null) addProperty("message", message)
            if (namespace != null) addProperty("namespace", namespace)
        }
        return CommandContext(
            channel = "device:bison-j3",
            command = command,
            data = data,
            rawJson = data.toString(),
        )
    }
}
