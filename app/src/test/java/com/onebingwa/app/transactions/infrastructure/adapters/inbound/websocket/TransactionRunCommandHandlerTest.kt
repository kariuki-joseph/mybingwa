package com.onebingwa.app.transactions.infrastructure.adapters.inbound.websocket

import com.onebingwa.app.commandcentre.domain.model.CommandContext
import com.onebingwa.app.commandcentre.domain.model.CommandId
import com.onebingwa.app.commandcentre.domain.model.CommandName
import com.onebingwa.app.offers.application.ports.outbound.OfferRunPort
import com.onebingwa.app.offers.infrastructure.adapters.inbound.websocket.OfferRunCommandHandler
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TransactionRunCommandHandlerTest {

    private val offerRunPort = mockk<OfferRunPort>(relaxed = true)
    private val handler = TransactionRunCommandHandler(offerRunPort)

    @Test
    fun `handles transaction run command`() = runTest {
        val context = context()

        assertTrue(handler.canHandle(context))
        assertFalse(handler.canHandle(context.copy(command = CommandName.reconstitute("offer.run"))))
        assertFalse(handler.canHandle(context.copy(command = CommandName.reconstitute("process_transaction"))))
        assertFalse(handler.canHandle(context.copy(command = CommandName.reconstitute("send_money"))))
    }

    @Test
    fun `does not steal offer run command`() = runTest {
        val offerHandler = OfferRunCommandHandler(offerRunPort)
        val offerContext = context(command = "offer.run")

        assertTrue(offerHandler.canHandle(offerContext))
        assertFalse(handler.canHandle(offerContext))
    }

    @Test
    fun `runs offer with transaction_id and command id`() = runTest {
        val serverTxn = java.util.UUID.fromString("aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaaaa")
        val commandId = CommandId.reconstitute("dddddddd-dddd-4ddd-8ddd-dddddddddddd")

        handler.handle(
            context(
                offerCode = "ocr",
                phones = listOf("0712345678"),
                amount = 50,
                clusterId = "cluster-1",
                transactionId = serverTxn.toString(),
                commandId = commandId,
            ),
        )

        coVerify(exactly = 1) {
            offerRunPort.run(
                offerCode = "ocr",
                phoneNumbers = listOf("0712345678"),
                amount = 50,
                namespace = "cluster-1",
                remoteTransactionId = serverTxn,
                commandId = commandId.value,
            )
        }
    }

    @Test
    fun `does not run when cluster partition is missing`() = runTest {
        handler.handle(context(offerCode = "ocr", phones = listOf("0712345678"), clusterId = null))

        coVerify(exactly = 0) { offerRunPort.run(any(), any(), any(), any(), any(), any()) }
    }

    private fun context(
        command: String = "transaction.run",
        offerCode: String? = "ocr",
        phones: List<String>? = listOf("0712345678"),
        amount: Int? = null,
        clusterId: String? = "cluster-1",
        transactionId: String? = null,
        commandId: CommandId? = null,
    ): CommandContext {
        val payload = buildMap<String, Any?> {
            if (offerCode != null) put("offer_code", offerCode)
            if (phones != null) put("phone_numbers", phones)
            if (amount != null) put("amount", amount)
            if (clusterId != null) put("cluster_id", clusterId)
            if (transactionId != null) put("transaction_id", transactionId)
        }
        return CommandContext(
            command = CommandName.reconstitute(command),
            payload = payload,
            id = commandId,
        )
    }
}
