package com.onebingwa.app.centrifugo.infrastructure.adapter.command

import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.onebingwa.app.centrifugo.domain.model.CommandContext
import com.onebingwa.app.ports.outbound.OfferRunPort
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
        assertFalse(handler.canHandle(context.copy(command = "send_money")))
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
            )
        }
    }

    @Test
    fun `does not run when cluster partition is missing`() = runTest {
        handler.handle(context(offerCode = "ocr", phones = listOf("0712345678")))

        coVerify(exactly = 0) { offerRunPort.run(any(), any(), any(), any()) }
    }

    private fun context(
        command: String = "offer.run",
        offerCode: String? = "ocr",
        phones: List<String>? = listOf("0712345678"),
        amount: Int? = null,
        clusterId: String? = null,
        namespace: String? = null,
    ): CommandContext {
        val data = JsonObject().apply {
            if (offerCode != null) addProperty("offer_code", offerCode)
            if (phones != null) {
                add("phone_numbers", JsonArray().apply { phones.forEach { add(it) } })
            }
            if (amount != null) addProperty("amount", amount)
            if (clusterId != null) addProperty("cluster_id", clusterId)
            if (namespace != null) addProperty("namespace", namespace)
        }
        return CommandContext(
            channel = "device:otter-7k",
            command = command,
            data = data,
            rawJson = data.toString(),
        )
    }
}
