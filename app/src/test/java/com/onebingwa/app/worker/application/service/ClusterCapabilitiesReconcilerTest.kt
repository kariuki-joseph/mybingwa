package com.onebingwa.app.worker.application.service

import com.onebingwa.app.commandcentre.domain.model.DeviceEvent
import com.onebingwa.app.data.remote.api.ApiService
import com.onebingwa.app.data.remote.api.response.ApiResponse
import com.onebingwa.app.offers.application.service.ClusterOffersReconciler
import com.onebingwa.app.offers.application.ports.outbound.OfferStorePort
import com.onebingwa.app.offers.infrastructure.adapters.inbound.websocket.ClusterOffersChangedHandler
import com.onebingwa.app.worker.application.ports.outbound.WorkerCredentialPort
import com.onebingwa.app.worker.domain.GroupSubscription
import com.onebingwa.app.worker.infrastructure.adapters.inbound.websocket.ClusterCapabilitiesChangedHandler
import com.onebingwa.app.worker.infrastructure.dto.ClusterCapabilitiesDto
import com.onebingwa.app.worker.infrastructure.dto.ClusterOfferDto
import com.onebingwa.app.worker.infrastructure.dto.ClusterOffers
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.test.runTest
import okhttp3.Headers
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.Response

class ClusterConfigReconcilerTest {

    @Test
    fun `ClusterOffersChanged replaces only that cluster document`() = runTest {
        val api = mockk<ApiService>()
        val offers = mockk<OfferStorePort>(relaxed = true)
        val credentials = mockk<WorkerCredentialPort>()
        val offerId = "33333333-3333-4333-8333-333333333333"
        coEvery { api.getClusterOffersDocument("cluster-a", null) } returns Response.success(
            ApiResponse(
                success = true,
                message = null,
                data = ClusterOffers(
                    version = 4,
                    offers = listOf(
                        ClusterOfferDto(
                            id = offerId,
                            ussdCode = "*100#",
                            code = "ocr",
                            version = 2,
                        ),
                    ),
                ),
            ),
            Headers.headersOf("ETag", "\"4\""),
        )
        val reconciler = ClusterOffersReconciler(api, offers, credentials)

        ClusterOffersChangedHandler(reconciler).handle(
            DeviceEvent.create(
                id = "evt-offers",
                type = "ClusterOffersChanged",
                timestamp = "2026-10-11T13:00:00.000Z",
                payload = mapOf("clusterId" to "cluster-a", "version" to 4),
            ),
        )

        coVerify(exactly = 1) {
            offers.replaceOffers("cluster-a", match { list ->
                list.size == 1 && list.single().code == "ocr" && list.single().namespace == "cluster-a"
            })
        }
    }

    @Test
    fun `ClusterCapabilitiesChanged updates only that cluster membership`() = runTest {
        val api = mockk<ApiService>()
        val credentials = mockk<WorkerCredentialPort>(relaxed = true)
        val membership = GroupSubscription.create(
            namespace = "cluster-a",
            groupName = "A",
            credential = "cred",
        )
        every { credentials.getMembership("cluster-a") } returns membership
        coEvery { api.getClusterCapabilities("cluster-a", null) } returns Response.success(
            ApiResponse(
                success = true,
                message = null,
                data = ClusterCapabilitiesDto(
                    clusterId = "cluster-a",
                    version = 3,
                    capabilities = listOf("run_ussd"),
                ),
            ),
        )
        val reconciler = ClusterCapabilitiesReconciler(api, credentials)
        val transform = slot<(GroupSubscription) -> GroupSubscription>()
        every { credentials.updateMembership("cluster-a", capture(transform)) } answers {
            val updated = transform.captured.invoke(membership)
            assertTrue(updated.allowsUssdDial())
            assertEquals("cluster-a", updated.namespace)
        }

        ClusterCapabilitiesChangedHandler(reconciler).handle(
            DeviceEvent.create(
                id = "evt-caps",
                type = "ClusterCapabilitiesChanged",
                timestamp = "2026-10-11T13:00:00.000Z",
                payload = mapOf("clusterId" to "cluster-a", "version" to 3),
            ),
        )

        coVerify(exactly = 1) { credentials.updateMembership("cluster-a", any()) }
    }
}
