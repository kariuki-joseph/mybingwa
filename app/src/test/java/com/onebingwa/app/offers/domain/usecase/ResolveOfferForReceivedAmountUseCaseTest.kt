package com.onebingwa.app.offers.domain.usecase

import com.onebingwa.app.ports.outbound.OfferStorePort
import com.onebingwa.app.testutil.fakes.FakeWorkerCredentialStore
import com.onebingwa.app.testutil.fixtures.OfferFixtures
import com.onebingwa.app.worker.domain.GroupSubscription
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.util.UUID

class ResolveOfferForReceivedAmountUseCaseTest {

    private val credentials = FakeWorkerCredentialStore()
    private val offers = mockk<OfferStorePort>()
    private val resolve = ResolveOfferForReceivedAmountUseCase(credentials, offers)

    @Test
    fun `process_transaction amount matches the locally synced offer price`() =
        runTest {
            val offerId = UUID.fromString("11111111-1111-4111-8111-111111111111")
            val local = OfferFixtures.create(
                id = offerId,
                name = "Ksh 6 data",
                price = 6,
                namespace = "ns-a",
            )
            credentials.upsertMembership(
                GroupSubscription.reconstitute(
                    namespace = "ns-a",
                    groupName = "Till 5-10",
                    credential = "dk_test",
                ),
            )
            coEvery { offers.getAllOffers("ns-a") } returns listOf(local)

            val matched = resolve(amount = 6, namespace = "ns-a")

            assertEquals(local, matched)
        }

    @Test
    fun `when several offers share a price uses the first local catalog match`() = runTest {
        val firstId = UUID.fromString("22222222-2222-4222-8222-222222222222")
        val secondId = UUID.fromString("33333333-3333-4333-8333-333333333333")
        val first = OfferFixtures.create(id = firstId, name = "First", price = 6, namespace = "ns-a")
        val second = OfferFixtures.create(id = secondId, name = "Second", price = 6, namespace = "ns-a")
        credentials.upsertMembership(
            GroupSubscription.reconstitute(
                namespace = "ns-a",
                groupName = "Till",
                credential = "dk_a",
            ),
        )
        coEvery { offers.getAllOffers("ns-a") } returns listOf(first, second)

        val matched = resolve(amount = 6, namespace = "ns-a")

        assertEquals(first, matched)
    }

    @Test
    fun `amount not in that namespace local offers does not run USSD`() = runTest {
        val catalog = OfferFixtures.create(price = 20, name = "Catalog 20", namespace = "ns-a")
        credentials.upsertMembership(
            GroupSubscription.reconstitute(
                namespace = "ns-a",
                groupName = "Till",
                credential = "dk_a",
            ),
        )
        coEvery { offers.getAllOffers("ns-a") } returns listOf(catalog)

        assertNull(resolve(amount = 6, namespace = "ns-a"))
    }

    @Test
    fun `without namespace uses the current joined group`() = runTest {
        val offerId = UUID.fromString("11111111-1111-4111-8111-111111111111")
        val current = OfferFixtures.create(id = offerId, price = 6, namespace = "ns-a", name = "Current")
        val other = OfferFixtures.create(price = 6, namespace = "ns-b", name = "Other")
        credentials.upsertMembership(
            GroupSubscription.reconstitute(
                namespace = "ns-a",
                groupName = "Till A",
                credential = "dk_a",
            ),
        )
        credentials.upsertMembership(
            GroupSubscription.reconstitute(
                namespace = "ns-b",
                groupName = "Till B",
                credential = "dk_b",
            ),
        )
        coEvery { offers.getAllOffers("ns-a") } returns listOf(current)
        coEvery { offers.getAllOffers("ns-b") } returns listOf(other)

        assertEquals(current, resolve(amount = 6))
    }

    @Test
    fun `same catalog offer uuid in two namespaces does not collide`() = runTest {
        val catalogId = UUID.fromString("11111111-1111-4111-8111-111111111111")
        val offerA = OfferFixtures.create(id = catalogId, price = 6, namespace = "ns-a", name = "A")
        val offerB = OfferFixtures.create(id = catalogId, price = 6, namespace = "ns-b", name = "B")
        credentials.upsertMembership(
            GroupSubscription.reconstitute(namespace = "ns-a", groupName = "Till A", credential = "dk_a"),
        )
        credentials.upsertMembership(
            GroupSubscription.reconstitute(namespace = "ns-b", groupName = "Till B", credential = "dk_b"),
        )
        coEvery { offers.getAllOffers("ns-a") } returns listOf(offerA)
        coEvery { offers.getAllOffers("ns-b") } returns listOf(offerB)

        assertEquals(offerA, resolve(amount = 6, namespace = "ns-a"))
        assertEquals(offerB, resolve(amount = 6, namespace = "ns-b"))
    }

    @Test
    fun `does not match another namespace offer at the same price`() = runTest {
        val other = OfferFixtures.create(price = 6, name = "Other till", namespace = "ns-b")
        credentials.upsertMembership(
            GroupSubscription.reconstitute(
                namespace = "ns-a",
                groupName = "Till A",
                credential = "dk_a",
            ),
        )
        coEvery { offers.getAllOffers("ns-a") } returns emptyList()

        assertNull(resolve(amount = 6, namespace = "ns-a"))
        assertEquals("Other till", other.name)
    }
}
