package com.onebingwa.app.worker.domain

import com.onebingwa.app.offers.application.ports.inbound.OffersPort
import com.onebingwa.app.testutil.fakes.FakeWorkerCredentialStore
import com.onebingwa.app.testutil.fixtures.OfferFixtures
import com.onebingwa.app.worker.application.ports.outbound.GroupJoinPort
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Test
import java.util.UUID

class GroupConfigSynchronizerTest {

    @Test
    fun `syncGroup persists offers under the cluster namespace`() = runTest {
        val clusterId = "9f4dc4a5-d0a4-4cbc-90f7-4064690d6fd5"
        val credentials = FakeWorkerCredentialStore()
        credentials.save(
            credential = "dk_test",
            namespace = clusterId,
            clusterName = "Till",
            capabilities = listOf("run_ussd"),
        )
        val offersHref = "https://api.example/api/v1/worker/groups/$clusterId/offers"
        val remote = OfferFixtures.create(
            id = UUID.fromString("11111111-1111-4111-8111-111111111111"),
            code = "sms_gitft_11",
            namespace = clusterId,
        )
        val groupJoin = mockk<GroupJoinPort>()
        coEvery { groupJoin.downloadGroupProfile(clusterId) } returns GroupWorkerProfile(
            slug = "falcon-wf",
            groups = listOf(
                GroupSummary(
                    namespace = clusterId,
                    name = "Till",
                    offersHref = offersHref,
                ),
            ),
        )
        coEvery { groupJoin.downloadGroupOffers(offersHref, clusterId) } returns listOf(remote)
        val offers = mockk<OffersPort>(relaxed = true)
        coEvery { offers.findLocalById(any()) } returns null

        GroupConfigSynchronizer(groupJoin, offers, credentials).syncGroup(clusterId)

        coVerify(exactly = 1) {
            offers.saveOffer(match { offer ->
                offer.code == "sms_gitft_11" && offer.namespace == clusterId
            })
        }
    }
}
