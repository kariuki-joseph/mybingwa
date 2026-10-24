package com.onebingwa.app.offers.infrastructure.adapters.inbound.websocket

import com.onebingwa.app.commandcentre.domain.model.CommandContext
import com.onebingwa.app.commandcentre.domain.model.CommandName
import com.onebingwa.app.worker.domain.GroupConfigSynchronizer
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertTrue
import org.junit.Test

class OffersSyncCommandHandlerTest {

    private val groupConfig = mockk<GroupConfigSynchronizer>(relaxed = true)
    private val handler = OffersSyncCommandHandler(groupConfig)

    @Test
    fun `handles offers sync command`() = runTest {
        val context = context(clusterId = "cluster-1")
        assertTrue(handler.canHandle(context))
    }

    @Test
    fun `syncs the cluster namespace from cluster_id`() = runTest {
        handler.handle(context(clusterId = "cluster-1", offerCode = "sms_gitft_11"))

        coVerify(exactly = 1) { groupConfig.syncGroup("cluster-1", "sms_gitft_11") }
        coVerify(exactly = 0) { groupConfig.syncAll(any()) }
    }

    @Test
    fun `syncs all groups when cluster_id is absent`() = runTest {
        handler.handle(context(offerCode = "sms_gitft_11"))

        coVerify(exactly = 1) { groupConfig.syncAll("sms_gitft_11") }
    }

    private fun context(
        offerCode: String? = null,
        clusterId: String? = null,
    ): CommandContext {
        val payload = buildMap<String, Any?> {
            if (offerCode != null) put("offer_code", offerCode)
            if (clusterId != null) put("cluster_id", clusterId)
        }
        return CommandContext(
            command = CommandName.reconstitute("offers.sync"),
            payload = payload,
        )
    }
}
