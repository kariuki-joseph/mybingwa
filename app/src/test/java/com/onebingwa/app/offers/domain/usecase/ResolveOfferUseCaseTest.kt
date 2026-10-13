package com.onebingwa.app.offers.domain.usecase

import com.onebingwa.app.offers.application.ports.outbound.OfferStorePort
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

class ResolveOfferUseCaseTest {

    private val credentials = FakeWorkerCredentialStore()
    private val offers = mockk<OfferStorePort>()
    private val resolve = ResolveOfferUseCase(credentials, offers)

    private val offerId = UUID.fromString("11111111-1111-4111-8111-111111111111")

    @Test
    fun `looks up a local offer by catalog id`() = runTest {
        val local = OfferFixtures.create(id = offerId, namespace = "ns-a")
        credentials.upsertMembership(
            GroupSubscription.reconstitute(
                namespace = "ns-a",
                groupName = "Till",
                credential = "dk_a",
            ),
        )
        coEvery { offers.getOffer("ns-a", offerId) } returns local

        assertEquals(local, resolve(offerId = offerId.toString(), namespace = "ns-a"))
    }

    @Test
    fun `returns null when offer id is missing`() = runTest {
        credentials.upsertMembership(
            GroupSubscription.reconstitute(
                namespace = "ns-a",
                groupName = "Till",
                credential = "dk_a",
            ),
        )

        assertNull(resolve(namespace = "ns-a"))
    }

    @Test
    fun `returns null for an invalid uuid`() = runTest {
        assertNull(resolve(offerId = "250mbs.544", namespace = "ns-a"))
    }
}
