package com.onebingwa.app.transactions.infrastructure.adapters.inbound.websocket

import com.onebingwa.app.commandcentre.domain.model.CommandContext
import com.onebingwa.app.commandcentre.domain.model.CommandName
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
        assertTrue(!handler.canHandle(context.copy(command = CommandName.reconstitute("send_money"))))
    }

    @Test
    fun `dispatches relayed SMS with namespace and offer identity`() = runTest {
        every { fingerprints.forMessage(any(), any(), any()) } returns "fp-1"
        val context = context(
            message = "UI3FF5AWDO Confirmed. Ksh6.00 received from 254712345678 JANE DOE.",
            namespace = "group-till",
            offerId = "11111111-1111-4111-8111-111111111111",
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
        assertEquals("11111111-1111-4111-8111-111111111111", captured.captured.offerId)
        assertEquals("fp-1", captured.captured.fingerprint)
    }

    @Test
    fun `threads server transaction_id and command id`() = runTest {
        every { fingerprints.forMessage(any(), any(), any()) } returns "fp-tx"
        val serverTxn = java.util.UUID.fromString("aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaaaa")
        val commandId = com.onebingwa.app.commandcentre.domain.model.CommandId.reconstitute(
            "dddddddd-dddd-4ddd-8ddd-dddddddddddd",
        )
        handler.handle(
            context(
                message = "UI3FF5AWDO Confirmed. Ksh6.00 received from 2547.",
                namespace = "cluster-1",
                transactionId = serverTxn.toString(),
                commandId = commandId,
            ),
        )

        val captured = slot<SmsContext>()
        coVerify(exactly = 1) { smsDispatcher.dispatch(capture(captured)) }
        assertEquals(serverTxn, captured.captured.remoteTransactionId)
        assertEquals(commandId.value, captured.captured.commandId)
    }

    @Test
    fun `uses cluster_id when namespace is absent`() = runTest {
        every { fingerprints.forMessage(any(), any(), any()) } returns "fp-2"
        val payload = buildMap<String, Any?> {
            put("message", "UI3FF5AWDO Confirmed. Ksh6.00 received from 2547.")
            put("group_id", "legacy-ignored")
            put("cluster_id", "cluster-1")
        }
        val context = CommandContext(
            command = CommandName.reconstitute("process_transaction"),
            payload = payload,
        )

        handler.handle(context)

        val captured = slot<SmsContext>()
        coVerify(exactly = 1) { smsDispatcher.dispatch(capture(captured)) }
        assertEquals("cluster-1", captured.captured.namespace)
    }

    @Test
    fun `prefers cluster_id over namespace`() = runTest {
        every { fingerprints.forMessage(any(), any(), any()) } returns "fp-3"
        val payload = buildMap<String, Any?> {
            put("message", "UI3FF5AWDO Confirmed. Ksh6.00 received from 2547.")
            put("cluster_id", "from-api")
            put("namespace", "from-legacy")
        }
        val context = CommandContext(
            command = CommandName.reconstitute("process_transaction"),
            payload = payload,
        )

        handler.handle(context)

        val captured = slot<SmsContext>()
        coVerify(exactly = 1) { smsDispatcher.dispatch(capture(captured)) }
        assertEquals("from-api", captured.captured.namespace)
    }

    private fun context(
        command: String = "process_transaction",
        message: String? = "UI3FF5AWDO Confirmed. Ksh6.00 received from 2547.",
        namespace: String? = "group-till",
        offerId: String? = null,
        transactionId: String? = null,
        commandId: com.onebingwa.app.commandcentre.domain.model.CommandId? = null,
    ): CommandContext {
        val payload = buildMap<String, Any?> {
            if (message != null) put("message", message)
            if (namespace != null) put("cluster_id", namespace)
            if (offerId != null) put("offer_id", offerId)
            if (transactionId != null) put("transaction_id", transactionId)
        }
        return CommandContext(
            command = CommandName.reconstitute(command),
            payload = payload,
            id = commandId,
        )
    }
}
