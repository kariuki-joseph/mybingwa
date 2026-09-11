package com.onebingwa.app.offers.infrastructure.adapter

import com.onebingwa.app.domain.customers.usecases.GetOrCreateCustomerUseCase
import com.onebingwa.app.domain.settings.repository.SettingsRepository
import com.onebingwa.app.domain.transactions.engine.DialUssdUseCase
import com.onebingwa.app.domain.transactions.usecases.ObserveTransactionStatusUseCase
import com.onebingwa.app.domain.ussd.repository.OfferSession
import com.onebingwa.app.offers.domain.enums.InputMode
import com.onebingwa.app.offers.domain.enums.OfferType
import com.onebingwa.app.offers.domain.enums.StepType
import com.onebingwa.app.offers.domain.model.Offer
import com.onebingwa.app.offers.domain.model.OfferVerificationInfo
import com.onebingwa.app.offers.domain.model.OfferStep
import com.onebingwa.app.offers.domain.port.outbound.OfferStorePort
import com.onebingwa.app.offers.domain.port.outbound.OfferVerificationPort
import com.onebingwa.app.testutil.fakes.FakeWorkerCredentialStore
import com.onebingwa.app.testutil.fixtures.OfferFixtures
import com.onebingwa.app.worker.domain.GroupSubscription
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.coVerifyOrder
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.UUID

class OffersAdapterTest {

    private val offerStore = mockk<OfferStorePort>(relaxed = true)
    private val offerVerification = mockk<OfferVerificationPort>(relaxed = true)
    private val credentials = FakeWorkerCredentialStore()
    private val adapter = OffersAdapter(
        offerStore = offerStore,
        offerVerification = offerVerification,
        settingsRepository = mockk<SettingsRepository>(relaxed = true),
        getOrCreateCustomerUseCase = mockk<GetOrCreateCustomerUseCase>(relaxed = true),
        dialUssdUseCase = mockk<DialUssdUseCase>(relaxed = true),
        observeTransactionStatusUseCase = mockk<ObserveTransactionStatusUseCase>(relaxed = true),
        offerSession = mockk<OfferSession>(relaxed = true),
        workerCredentials = credentials,
    )

    @Test
    fun `createVerified stamps current namespace when blank`() = runTest {
        credentials.upsertMembership(
            GroupSubscription(groupId = "ns-a", groupName = "Till A", credential = "dk_a"),
        )
        val offer = OfferFixtures.dataOffer()
        val verificationInfo = OfferVerificationInfo(
            offerId = offer.id,
            code = offer.ussdCode,
            version = 1,
            steps = listOf(
                OfferStep(type = StepType.INPUT, inputMode = InputMode.STATIC, inputValue = "0712345678"),
            ),
        )

        adapter.createVerified(offer, verificationInfo)

        coVerify {
            offerStore.addOffer(offer.copy(isVerified = true, namespace = "ns-a"))
            offerVerification.save(verificationInfo.copy(namespace = "ns-a"))
        }
    }

    @Test
    fun `getOffer defaults to the current namespace`() = runTest {
        val catalogId = UUID.randomUUID()
        val offerA = OfferFixtures.create(id = catalogId, name = "A", namespace = "ns-a")
        val offerB = OfferFixtures.create(id = catalogId, name = "B", namespace = "ns-b")
        credentials.upsertMembership(
            GroupSubscription(groupId = "ns-a", groupName = "Till A", credential = "dk_a"),
        )
        credentials.upsertMembership(
            GroupSubscription(groupId = "ns-b", groupName = "Till B", credential = "dk_b"),
        )
        coEvery { offerStore.getOffer("ns-a", catalogId) } returns offerA
        coEvery { offerStore.getOffer("ns-b", catalogId) } returns offerB

        assertEquals(offerA, adapter.getOffer(catalogId))
        assertEquals(offerB, adapter.getOffer(catalogId, "ns-b"))
    }

    @Test
    fun `deleteOffer removes verification before offer when verified`() = runTest {
        val offer = OfferFixtures.verifiedDataOffer()

        adapter.deleteOffer(offer)

        coVerifyOrder {
            offerVerification.deleteByOfferId(offer.id, offer.namespace)
            offerStore.deleteOffer(offer)
        }
    }

    @Test
    fun `deleteOffer skips verification when not verified`() = runTest {
        val offer = OfferFixtures.dataOffer()

        adapter.deleteOffer(offer)

        coVerify(exactly = 0) { offerVerification.deleteByOfferId(any(), any()) }
        coVerify(exactly = 1) { offerStore.deleteOffer(offer) }
    }

    @Test
    fun `clearOffersByNamespace deletes only that namespace`() = runTest {
        adapter.clearOffersByNamespace("ns-a")

        coVerify { offerVerification.deleteByNamespace("ns-a") }
        coVerify { offerStore.deleteOffersByNamespace("ns-a") }
        coVerify(exactly = 0) { offerVerification.deleteByNamespace("ns-b") }
        coVerify(exactly = 0) { offerStore.deleteOffersByNamespace("ns-b") }
    }

    @Test
    fun `clearLocalClusterOffers wipes only the current namespace`() = runTest {
        credentials.upsertMembership(
            GroupSubscription(groupId = "ns-a", groupName = "Till A", credential = "dk_a"),
        )
        credentials.upsertMembership(
            GroupSubscription(groupId = "ns-b", groupName = "Till B", credential = "dk_b"),
        )

        adapter.clearLocalClusterOffers()

        coVerify { offerStore.deleteOffersByNamespace("ns-a") }
        coVerify { offerVerification.deleteByNamespace("ns-a") }
        coVerify(exactly = 0) { offerStore.deleteOffersByNamespace("ns-b") }
        coVerify(exactly = 0) { offerStore.clearLocalOffers() }
        coVerify(exactly = 0) { offerVerification.clear() }
    }

    @Test
    fun `syncSavedOffers updates remote fields but keeps local name and price`() = runTest {
        val localId = UUID.randomUUID()
        val local = OfferFixtures.create(
            id = localId,
            name = "My sell name",
            ussdCode = "*180*5*1#",
            price = 55,
            type = OfferType.DATA,
            isVerified = true,
            namespace = "ns-a",
        )
        credentials.upsertMembership(
            GroupSubscription(groupId = "ns-a", groupName = "Till A", credential = "dk_a"),
        )
        val localVerification = OfferVerificationInfo(
            offerId = localId,
            code = "250mbs.544",
            version = 1,
            maxPagination = 3,
            steps = listOf(
                OfferStep(type = StepType.INPUT, inputMode = InputMode.STATIC, inputValue = "1"),
            ),
            namespace = "ns-a",
        )
        val remoteOffer = Offer(
            id = UUID.randomUUID(),
            name = "Remote catalog name",
            ussdCode = "*544*250#",
            price = 250,
            type = OfferType.VOICE,
            isVerified = true,
        )
        val remoteVerification = OfferVerificationInfo(
            offerId = remoteOffer.id,
            code = "250mbs.544",
            version = 4,
            maxPagination = 7,
            steps = listOf(
                OfferStep(type = StepType.INPUT, inputMode = InputMode.STATIC, inputValue = "2"),
                OfferStep(type = StepType.SELECT, pattern = "OK"),
            ),
        )

        coEvery { offerStore.getSignatureOffers() } returns listOf(remoteOffer to remoteVerification)
        coEvery { offerStore.getAllOffers("ns-a") } returns listOf(local)
        coEvery { offerVerification.findByOfferId(localId, "ns-a") } returns localVerification

        adapter.syncSavedOffers(offerCode = "250mbs.544")

        coVerify {
            offerStore.updateOffer(
                local.copy(
                    name = "My sell name",
                    price = 55,
                    ussdCode = "*544*250#",
                    type = OfferType.VOICE,
                    isVerified = true,
                ),
            )
            offerVerification.save(
                remoteVerification.copy(offerId = localId, namespace = "ns-a"),
            )
        }
    }

    @Test
    fun `syncing namespace A offers leaves namespace B partition intact`() = runTest {
        val offerA = OfferFixtures.create(
            id = UUID.randomUUID(),
            name = "Group A sell",
            ussdCode = "*544*250#",
            price = 55,
            type = OfferType.DATA,
            isVerified = true,
            namespace = "ns-a",
        )
        val offerB = OfferFixtures.create(
            id = UUID.randomUUID(),
            name = "Group B sell",
            ussdCode = "*180*5*1#",
            price = 20,
            type = OfferType.DATA,
            isVerified = true,
            namespace = "ns-b",
        )
        credentials.upsertMembership(
            GroupSubscription(
                groupId = "ns-a",
                groupName = "Till A",
                credential = "dk_a",
                offerIds = setOf(offerA.id.toString()),
            ),
        )
        credentials.upsertMembership(
            GroupSubscription(
                groupId = "ns-b",
                groupName = "Till B",
                credential = "dk_b",
                offerIds = setOf(offerB.id.toString()),
                lastSyncCursor = "cursor-b",
                lastSyncedAt = 99L,
            ),
        )
        val remoteA = Offer(
            id = UUID.randomUUID(),
            name = "Remote A",
            ussdCode = "*544*999#",
            price = 250,
            type = OfferType.VOICE,
            isVerified = true,
        )
        val remoteVerification = OfferVerificationInfo(
            offerId = remoteA.id,
            code = "250mbs.544",
            version = 2,
            steps = emptyList(),
        )
        coEvery { offerStore.getSignatureOffers() } returns listOf(remoteA to remoteVerification)
        coEvery { offerStore.getAllOffers("ns-a") } returns listOf(offerA)
        coEvery { offerStore.getAllOffers("ns-b") } returns listOf(offerB)
        coEvery { offerVerification.findByOfferId(offerA.id, "ns-a") } returns OfferVerificationInfo(
            offerId = offerA.id,
            code = "250mbs.544",
            version = 1,
            steps = emptyList(),
            namespace = "ns-a",
        )

        adapter.syncSavedOffers(offerCode = "250mbs.544", namespace = "ns-a")

        coVerify {
            offerStore.updateOffer(
                offerA.copy(
                    name = "Group A sell",
                    price = 55,
                    ussdCode = "*544*999#",
                    type = OfferType.VOICE,
                    isVerified = true,
                ),
            )
        }
        coVerify(exactly = 0) { offerStore.updateOffer(match { it.id == offerB.id }) }
        coVerify(exactly = 0) { offerStore.getAllOffers("ns-b") }
        val groupB = credentials.getMembership("ns-b")!!
        assertEquals(setOf(offerB.id.toString()), groupB.offerIds)
        assertEquals("cursor-b", groupB.lastSyncCursor)
        assertEquals(99L, groupB.lastSyncedAt)
        assert(!credentials.getSyncState("ns-b").inFlight)
        assert(credentials.getMembership("ns-a") != null)
        assert(credentials.getMembership("ns-b") != null)
    }
}
