package com.example.bingwahybrid.domain.offers.usecase

import com.example.bingwahybrid.testutil.TestFakes
import com.example.bingwahybrid.testutil.UseCaseHiltTest
import com.example.bingwahybrid.testutil.fixtures.OfferFixtures
import dagger.hilt.android.testing.HiltAndroidTest
import io.mockk.coVerify
import io.mockk.coVerifyOrder
import kotlinx.coroutines.test.runTest
import org.junit.Test
import javax.inject.Inject

@HiltAndroidTest
class DeleteOfferUseCaseTest : UseCaseHiltTest() {

    @Inject
    lateinit var useCase: DeleteOfferUseCase

    @Test
    fun `deletes verification before offer when offer is verified`() = runTest {
        val offer = OfferFixtures.verifiedDataOffer()

        useCase(offer)

        coVerifyOrder {
            TestFakes.offerVerificationRepository.deleteByOfferId(offer.id)
            TestFakes.offerRepository.deleteOffer(offer)
        }
    }

    @Test
    fun `skips verification delete when offer is not verified`() = runTest {
        val offer = OfferFixtures.dataOffer()

        useCase(offer)

        coVerify(exactly = 0) { TestFakes.offerVerificationRepository.deleteByOfferId(any()) }
        coVerify(exactly = 1) { TestFakes.offerRepository.deleteOffer(offer) }
    }
}
