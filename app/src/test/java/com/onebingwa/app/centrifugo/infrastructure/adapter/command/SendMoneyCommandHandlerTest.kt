package com.onebingwa.app.centrifugo.infrastructure.adapter.command

import com.google.gson.JsonObject
import com.onebingwa.app.centrifugo.domain.model.CommandContext
import com.onebingwa.app.ports.outbound.SendMoneyPort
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
        assertFalse(handler.canHandle(context.copy(command = "offer.run")))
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
        val data = JsonObject().apply {
            if (offerCode != null) addProperty("offer_code", offerCode)
            if (phone != null) addProperty("phone", phone)
            if (amount != null) addProperty("amount", amount)
            if (transferId != null) addProperty("transfer_id", transferId)
            if (clusterId != null) addProperty("cluster_id", clusterId)
        }
        return CommandContext(
            channel = "device:otter-7k",
            command = command,
            data = data,
            rawJson = data.toString(),
        )
    }
}
