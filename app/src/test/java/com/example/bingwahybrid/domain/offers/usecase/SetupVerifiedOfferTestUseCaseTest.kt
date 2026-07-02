package com.example.bingwahybrid.domain.offers.usecase

import com.example.bingwahybrid.testutil.TestFakes
import com.example.bingwahybrid.testutil.UseCaseHiltTest
import com.example.bingwahybrid.testutil.fixtures.OfferFixtures
import dagger.hilt.android.testing.HiltAndroidTest
import io.mockk.coEvery
import io.mockk.coVerify
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.UUID
import javax.inject.Inject

@HiltAndroidTest
class SetupVerifiedOfferTestUseCaseTest : UseCaseHiltTest() {

    @Inject
    lateinit var useCase: SetupVerifiedOfferTestUseCase

    @Test
    fun `marks offer verified and saves verification steps`() = runTest {
        val offer = OfferFixtures.dataOffer()
        coEvery { TestFakes.offerRepository.getOfferById(offer.id) } returns offer

        val result = useCase.execute(offerId = offer.id)

        assertTrue(result.isSuccess)
        coVerify(exactly = 1) { TestFakes.offerRepository.updateOffer(offer.copy(isVerified = true)) }
        coVerify(exactly = 1) { TestFakes.offerVerificationRepository.save(any()) }
    }

    @Test
    fun `fails when offer id is not found`() = runTest {
        val missingId = UUID.randomUUID()
        coEvery { TestFakes.offerRepository.getOfferById(missingId) } returns null

        val result = useCase.execute(offerId = missingId)

        assertTrue(result.isFailure)
        coVerify(exactly = 0) { TestFakes.offerVerificationRepository.save(any()) }
    }
}
