package com.onebingwa.app.offers.infrastructure.adapters.inbound.websocket

import com.onebingwa.app.commandcentre.domain.model.CommandContext
import com.onebingwa.app.commandcentre.domain.model.CommandName
import com.onebingwa.app.offers.application.ports.outbound.OfferRunPort
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class OfferRunCommandHandlerTest {

    private val offerRunPort = mockk<OfferRunPort>(relaxed = true)
    private val handler = OfferRunCommandHandler(offerRunPort)

    @Test
    fun `handles offer run command`() = runTest {
        val context = context()

        assertTrue(handler.canHandle(context))
        assertFalse(handler.canHandle(context.copy(command = CommandName.reconstitute("send_money"))))
    }

    @Test
    fun `runs offer with cluster_id as namespace`() = runTest {
        handler.handle(
            context(
                offerCode = "ocr",
                phones = listOf("0712345678"),
                amount = 50,
                clusterId = "cluster-1",
            ),
        )

        coVerify(exactly = 1) {
            offerRunPort.run(
                offerCode = "ocr",
                phoneNumbers = listOf("0712345678"),
                amount = 50,
                namespace = "cluster-1",
                remoteTransactionId = null,
                commandId = null,
            )
        }
    }

    @Test
    fun `falls back to namespace when cluster_id is absent`() = runTest {
        handler.handle(
            context(
                offerCode = "ocr",
                phones = listOf("0712345678"),
                namespace = "ns-legacy",
            ),
        )

        coVerify(exactly = 1) {
            offerRunPort.run(
                offerCode = "ocr",
                phoneNumbers = listOf("0712345678"),
                amount = null,
                namespace = "ns-legacy",
                remoteTransactionId = null,
                commandId = null,
            )
        }
    }

    @Test
    fun `prefers cluster_id over namespace`() = runTest {
        handler.handle(
            context(
                offerCode = "ocr",
                phones = listOf("0712345678"),
                clusterId = "from-api",
                namespace = "from-legacy",
            ),
        )

        coVerify(exactly = 1) {
            offerRunPort.run(
                offerCode = "ocr",
                phoneNumbers = listOf("0712345678"),
                amount = null,
                namespace = "from-api",
                remoteTransactionId = null,
                commandId = null,
            )
        }
    }

    @Test
    fun `passes server transaction_id and command id through`() = runTest {
        val serverTxn = java.util.UUID.fromString("aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaaaa")
        val commandId = com.onebingwa.app.commandcentre.domain.model.CommandId.reconstitute(
            "dddddddd-dddd-4ddd-8ddd-dddddddddddd",
        )
        handler.handle(
            context(
                offerCode = "ocr",
                phones = listOf("0712345678"),
                clusterId = "cluster-1",
                transactionId = serverTxn.toString(),
                commandId = commandId,
            ),
        )

        coVerify(exactly = 1) {
            offerRunPort.run(
                offerCode = "ocr",
                phoneNumbers = listOf("0712345678"),
                amount = null,
                namespace = "cluster-1",
                remoteTransactionId = serverTxn,
                commandId = commandId.value,
            )
        }
    }

    @Test
    fun `does not run when cluster partition is missing`() = runTest {
        handler.handle(context(offerCode = "ocr", phones = listOf("0712345678")))

        coVerify(exactly = 0) { offerRunPort.run(any(), any(), any(), any(), any(), any()) }
    }

    private fun context(
        command: String = "offer.run",
        offerCode: String? = "ocr",
        phones: List<String>? = listOf("0712345678"),
        amount: Int? = null,
        clusterId: String? = null,
        namespace: String? = null,
        transactionId: String? = null,
        commandId: com.onebingwa.app.commandcentre.domain.model.CommandId? = null,
    ): CommandContext {
        val payload = buildMap<String, Any?> {
            if (offerCode != null) put("offer_code", offerCode)
            if (phones != null) put("phone_numbers", phones)
            if (amount != null) put("amount", amount)
            if (clusterId != null) put("cluster_id", clusterId)
            if (namespace != null) put("namespace", namespace)
            if (transactionId != null) put("transaction_id", transactionId)
        }
        return CommandContext(
            command = CommandName.reconstitute(command),
            payload = payload,
            id = commandId,
        )
    }
}
