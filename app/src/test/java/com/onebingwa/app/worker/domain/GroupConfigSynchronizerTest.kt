package com.onebingwa.app.worker.domain

import com.onebingwa.app.offers.domain.enums.OfferType
import com.onebingwa.app.offers.domain.model.LocalOffer
import com.onebingwa.app.offers.domain.model.Offer
import com.onebingwa.app.ports.inbound.OffersPort
import com.onebingwa.app.ports.outbound.GroupJoinPort
import com.onebingwa.app.testutil.fakes.FakeWorkerCredentialStore
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.UUID

class GroupConfigSynchronizerTest {

    @Test
    fun `enrollment persists capabilities from the api`() = runTest {
        val credentials = FakeWorkerCredentialStore()
        val offers = mockk<OffersPort>(relaxed = true)
        val groupJoin = mockk<GroupJoinPort>()
        coEvery { groupJoin.downloadGroupOffers(any(), any()) } returns emptyList()
        coEvery { groupJoin.downloadGroupProfile(any()) } returns null
        val sync = GroupConfigSynchronizer(groupJoin, offers, credentials)

        sync.applyEnrollment(enrollment("group-a", "Till A", "dk_a"))

        assertEquals(
            listOf(ClusterCapability.RUN_USSD),
            credentials.getMembership("group-a")?.serializedCapabilities(),
        )
        coVerify(exactly = 0) { groupJoin.downloadGroupOffers(any(), any()) }
    }

    @Test
    fun `enrollment persists group description from the api`() = runTest {
        val credentials = FakeWorkerCredentialStore()
        val offers = mockk<OffersPort>(relaxed = true)
        val groupJoin = mockk<GroupJoinPort>()
        coEvery { groupJoin.downloadGroupOffers(any(), any()) } returns emptyList()
        coEvery { groupJoin.downloadGroupProfile(any()) } returns null
        val sync = GroupConfigSynchronizer(groupJoin, offers, credentials)

        sync.applyEnrollment(
            enrollment("group-a", "Till A", "dk_a").copy(description = "Front till"),
        )

        assertEquals("Front till", credentials.getMembership("group-a")?.description)
    }

    @Test
    fun `device can belong to two groups at once`() = runTest {
        val credentials = FakeWorkerCredentialStore()
        val offers = mockk<OffersPort>(relaxed = true)
        val groupJoin = mockk<GroupJoinPort>()
        coEvery { groupJoin.downloadGroupOffers(any(), any()) } returns emptyList()
        coEvery { groupJoin.downloadGroupProfile(any()) } returns null
        val sync = GroupConfigSynchronizer(groupJoin, offers, credentials)

        sync.applyEnrollment(enrollment("group-a", "Till A", "dk_a"))
        sync.applyEnrollment(enrollment("group-b", "Till B", "dk_b"))

        assertEquals(listOf("group-a", "group-b"), credentials.getMemberships().map { it.namespace })
        assertEquals("dk_a", credentials.getCredential("group-a"))
        assertEquals("dk_b", credentials.getCredential("group-b"))
    }

    @Test
    fun `syncing group A leaves group B settings and sync cursor intact`() = runTest {
        val credentials = FakeWorkerCredentialStore()
        val offerA = offer("A")
        val offerB = offer("B")
        credentials.upsertMembership(
            GroupSubscription.reconstitute(
                namespace = "group-a",
                groupName = "Till A",
                credential = "dk_a",
                capabilities = listOf(ClusterCapability.RUN_USSD),
                offerIds = setOf(offerA.id.toString()),
            ),
        )
        credentials.upsertMembership(
            GroupSubscription.reconstitute(
                namespace = "group-b",
                groupName = "Till B",
                credential = "dk_b",
                capabilities = listOf(ClusterCapability.SEND_MESSAGES),
                offerIds = setOf(offerB.id.toString()),
                lastSyncCursor = "cursor-b",
                lastSyncedAt = 42L,
            ),
        )
        val offers = mockk<OffersPort>(relaxed = true)
        val href = "https://api.onebingwa.com/api/v1/worker/groups/group-a/offers"
        val remoteA = LocalOffer(
            id = offerA.id,
            ussdCode = "*544*999#",
            steps = emptyList(),
        )
        coEvery { offers.findLocalById(offerA.id.toString()) } returns offerA
        val groupJoin = mockk<GroupJoinPort>()
        coEvery { groupJoin.downloadGroupOffers(href, "group-a") } returns listOf(remoteA)
        coEvery { groupJoin.downloadGroupProfile("group-a") } returns GroupWorkerProfile(
            groups = listOf(
                GroupSummary(
                    namespace = "group-a",
                    name = "Till A",
                    description = "Front till",
                    capabilities = listOf(ClusterCapability.RUN_USSD),
                    offersHref = href,
                ),
            ),
        )
        val sync = GroupConfigSynchronizer(groupJoin, offers, credentials)

        sync.syncGroup("group-a")

        val groupB = credentials.getMembership("group-b")!!
        assertEquals(setOf(offerB.id.toString()), groupB.offerIds)
        assertEquals("cursor-b", groupB.lastSyncCursor)
        assertEquals(42L, groupB.lastSyncedAt)
        assertEquals(listOf(ClusterCapability.SEND_MESSAGES), groupB.serializedCapabilities())
        coVerify { groupJoin.downloadGroupOffers(href, "group-a") }
        coVerify(exactly = 0) { groupJoin.downloadGroupOffers(any(), "group-b") }
        assertEquals("Front till", credentials.getMembership("group-a")?.description)
        assertTrue(!credentials.getSyncState("group-b").inFlight)
    }

    @Test
    fun `profile groups list updates the other membership description`() = runTest {
        val credentials = FakeWorkerCredentialStore()
        credentials.save("dk_a", "group-a", "Till A", emptyList())
        credentials.save("dk_b", "group-b", "Till B", emptyList())
        val offers = mockk<OffersPort>(relaxed = true)
        val groupJoin = mockk<GroupJoinPort>()
        coEvery { groupJoin.downloadGroupOffers(any(), any()) } returns emptyList()
        coEvery { groupJoin.downloadGroupProfile("group-a") } returns GroupWorkerProfile(
            groups = listOf(
                GroupSummary(
                    "group-a",
                    "Till A",
                    "Front till",
                    offersHref = "https://api.onebingwa.com/api/v1/worker/groups/group-a/offers",
                ),
                GroupSummary(
                    namespace = "group-b",
                    name = "Inbox",
                    description = "SMS replies",
                    capabilities = listOf(ClusterCapability.SEND_MESSAGES),
                    offersHref = "https://api.onebingwa.com/api/v1/worker/groups/group-b/offers",
                ),
            ),
        )
        val sync = GroupConfigSynchronizer(groupJoin, offers, credentials)

        sync.syncGroup("group-a")

        assertEquals("Front till", credentials.getMembership("group-a")?.description)
        assertEquals("Inbox", credentials.getMembership("group-b")?.groupName)
        assertEquals("SMS replies", credentials.getMembership("group-b")?.description)
        assertEquals(
            listOf(ClusterCapability.SEND_MESSAGES),
            credentials.getMembership("group-b")?.serializedCapabilities(),
        )
        assertEquals(emptyList<Int>(), credentials.getMembership("group-b")?.routingAmounts)
        assertEquals(emptyList<com.onebingwa.app.worker.domain.OfferSellPrice>(), credentials.getMembership("group-b")?.offerSellPrices)
    }

    @Test
    fun `sync skips offers when group has no offers link`() = runTest {
        val credentials = FakeWorkerCredentialStore()
        credentials.save("dk_a", "group-a", "Till A", listOf(ClusterCapability.RUN_USSD))
        val offers = mockk<OffersPort>(relaxed = true)
        val groupJoin = mockk<GroupJoinPort>()
        coEvery { groupJoin.downloadGroupProfile("group-a") } returns GroupWorkerProfile(
            groups = listOf(
                GroupSummary(
                    namespace = "group-a",
                    name = "Till A",
                    description = "No catalog",
                    capabilities = listOf(ClusterCapability.SEND_MESSAGES),
                ),
            ),
        )
        val sync = GroupConfigSynchronizer(groupJoin, offers, credentials)

        sync.syncGroup("group-a")

        assertEquals("No catalog", credentials.getMembership("group-a")?.description)
        assertEquals(
            listOf(ClusterCapability.SEND_MESSAGES),
            credentials.getMembership("group-a")?.serializedCapabilities(),
        )
        coVerify(exactly = 0) { groupJoin.downloadGroupOffers(any(), any()) }
        coVerify(exactly = 0) { offers.createVerified(any(), any()) }
        coVerify(exactly = 0) { offers.replaceVerified(any(), any()) }
        assertTrue(!credentials.getSyncState("group-a").inFlight)
    }

    @Test
    fun `refreshProfiles updates identity without rescanning offers`() = runTest {
        val credentials = FakeWorkerCredentialStore()
        credentials.upsertMembership(
            GroupSubscription.reconstitute(
                namespace = "group-a",
                groupName = "Till A",
                credential = "dk_a",
                description = "Old desk",
            ),
        )
        val offers = mockk<OffersPort>(relaxed = true)
        val groupJoin = mockk<GroupJoinPort>()
        coEvery { groupJoin.downloadGroupProfile("group-a") } returns GroupWorkerProfile(
            groups = listOf(
                GroupSummary(
                    namespace = "group-a",
                    name = "Till A renamed",
                    description = "Front till",
                    capabilities = listOf(ClusterCapability.RUN_USSD),
                ),
            ),
        )
        val sync = GroupConfigSynchronizer(groupJoin, offers, credentials)

        sync.refreshProfiles("group-a")

        assertEquals("Till A renamed", credentials.getMembership("group-a")?.groupName)
        assertEquals("Front till", credentials.getMembership("group-a")?.description)
        assertEquals(
            listOf(ClusterCapability.RUN_USSD),
            credentials.getMembership("group-a")?.serializedCapabilities(),
        )
        coVerify(exactly = 0) { groupJoin.downloadGroupOffers(any(), any()) }
        coVerify(exactly = 0) { offers.createVerified(any(), any()) }
        coVerify(exactly = 0) { offers.replaceVerified(any(), any()) }
    }

    @Test
    fun `unsubscribing from one group removes only that partition`() = runTest {
        val credentials = FakeWorkerCredentialStore()
        credentials.save("dk_a", "group-a", "Till A", listOf(ClusterCapability.RUN_USSD))
        credentials.updateMembership("group-a") { it.copy(offerIds = setOf("offer-a")) }
        credentials.save("dk_b", "group-b", "Till B", emptyList())
        val stored = mutableListOf(offer("A").copy(namespace = "group-a"), offer("B").copy(namespace = "group-b"))
        val offers = mockk<OffersPort>(relaxed = true)
        coEvery { offers.clearOffersByNamespace(any()) } coAnswers {
            val namespace = firstArg<String>()
            stored.removeAll { it.namespace == namespace }
        }
        val groupJoin = mockk<GroupJoinPort>(relaxed = true)
        val sync = GroupConfigSynchronizer(groupJoin, offers, credentials)

        sync.unsubscribe("group-a")

        coVerify { groupJoin.leaveGroup("group-a") }
        coVerify { offers.clearOffersByNamespace("group-a") }
        coVerify(exactly = 0) { offers.clearOffersByNamespace("group-b") }
        coVerify(exactly = 0) { groupJoin.leaveGroup("group-b") }
        assertEquals(listOf("group-b"), stored.map { it.namespace })
        assertNull(credentials.getMembership("group-a"))
        assertEquals("group-b", credentials.getMemberships().single().namespace)
        assertEquals("dk_b", credentials.getCredential("group-b"))
    }

    @Test
    fun `leaving group A does not delete group B offers`() = runTest {
        val credentials = FakeWorkerCredentialStore()
        val offerA = offer("A").copy(namespace = "group-a")
        val offerB = offer("B").copy(namespace = "group-b")
        credentials.save("dk_a", "group-a", "Till A", emptyList())
        credentials.updateMembership("group-a") {
            it.copy(offerIds = setOf("${offerA.namespace}/${offerA.id}"))
        }
        credentials.save("dk_b", "group-b", "Till B", emptyList())
        credentials.updateMembership("group-b") {
            it.copy(offerIds = setOf("${offerB.namespace}/${offerB.id}"))
        }
        val stored = mutableListOf(offerA, offerB)
        val offers = mockk<OffersPort>(relaxed = true)
        coEvery { offers.clearOffersByNamespace(any()) } coAnswers {
            stored.removeAll { it.namespace == firstArg<String>() }
        }
        val sync = GroupConfigSynchronizer(mockk(relaxed = true), offers, credentials)

        sync.unsubscribe("group-a")

        assertEquals(listOf(offerB), stored)
        assertNull(credentials.getMembership("group-a"))
        assertEquals("group-b", credentials.getMemberships().single().namespace)
    }

    @Test
    fun `failed leave keeps local membership and offers`() = runTest {
        val credentials = FakeWorkerCredentialStore()
        val offerA = offer("A").copy(namespace = "group-a")
        credentials.save("dk_a", "group-a", "Till A", emptyList())
        val stored = mutableListOf(offerA)
        val offers = mockk<OffersPort>(relaxed = true)
        coEvery { offers.clearOffersByNamespace(any()) } coAnswers {
            stored.removeAll { it.namespace == firstArg<String>() }
        }
        val groupJoin = mockk<GroupJoinPort>()
        coEvery { groupJoin.leaveGroup("group-a") } throws Exception("offline")
        val sync = GroupConfigSynchronizer(groupJoin, offers, credentials)

        try {
            sync.unsubscribe("group-a")
            org.junit.Assert.fail("expected leave to fail")
        } catch (error: Exception) {
            assertEquals("offline", error.message)
        }

        coVerify(exactly = 0) { offers.clearOffersByNamespace(any()) }
        assertEquals(listOf(offerA), stored)
        assertEquals("group-a", credentials.getMembership("group-a")?.namespace)
    }

    private fun enrollment(
        namespace: String,
        name: String,
        credential: String,
    ) = GroupEnrollment.create(
        namespace = namespace,
        clusterName = name,
        capabilities = listOf(ClusterCapability.RUN_USSD),
        deviceId = "otter-7k",
        deviceName = "Cedar",
        credential = credential,
    )

    private fun offer(label: String) = Offer.reconstitute(
        id = UUID.randomUUID(),
        name = label,
        ussdCode = "*544*1#",
        price = 10,
        type = OfferType.DATA,
    )
}
