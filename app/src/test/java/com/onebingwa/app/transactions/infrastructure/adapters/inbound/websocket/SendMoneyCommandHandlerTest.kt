package com.onebingwa.app.transactions.infrastructure.adapters.inbound.websocket

import com.onebingwa.app.commandcentre.domain.model.CommandContext
import com.onebingwa.app.commandcentre.domain.model.CommandName
import com.onebingwa.app.transactions.application.ports.outbound.SendMoneyPort
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SendMoneyCommandHandlerTest {

    private val sendMoneyPort = mockk<SendMoneyPort>(relaxed = true)
    private val handler = SendMoneyCommandHandler(sendMoneyPort)

    @Test
    fun `handles send_money command`() = runTest {
        val context = context()

        assertTrue(handler.canHandle(context))
        assertFalse(handler.canHandle(context.copy(command = CommandName.reconstitute("offer.run"))))
    }

    @Test
    fun `sends money with cluster_id as namespace`() = runTest {
        handler.handle(
            context(
                phone = "0712345678",
                amount = 100,
                transferId = "xfer-1",
                clusterId = "cluster-1",
            ),
        )

        coVerify(exactly = 1) {
            sendMoneyPort.send(
                offerCode = "send_money",
                phone = "0712345678",
                amount = 100,
                transferId = "xfer-1",
                namespace = "cluster-1",
            )
        }
    }

    @Test
    fun `does not send when cluster partition is missing`() = runTest {
        handler.handle(
            context(
                phone = "0712345678",
                amount = 100,
                transferId = "xfer-1",
            ),
        )

        coVerify(exactly = 0) { sendMoneyPort.send(any(), any(), any(), any(), any()) }
    }

    private fun context(
        command: String = "send_money",
        offerCode: String? = null,
        phone: String? = "0712345678",
        amount: Int? = 100,
        transferId: String? = "xfer-1",
        clusterId: String? = null,
    ): CommandContext {
        val payload = buildMap<String, Any?> {
            if (offerCode != null) put("offer_code", offerCode)
            if (phone != null) put("phone", phone)
            if (amount != null) put("amount", amount)
            if (transferId != null) put("transfer_id", transferId)
            if (clusterId != null) put("cluster_id", clusterId)
        }
        return CommandContext(
            command = CommandName.reconstitute(command),
            payload = payload,
        )
    }
}
