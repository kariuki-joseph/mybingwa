package com.example.bingwahybrid.domain.sitelink.usecase

import com.example.bingwahybrid.testutil.TestFakes
import com.example.bingwahybrid.testutil.UseCaseHiltTest
import com.example.bingwahybrid.testutil.fixtures.OfferFixtures
import dagger.hilt.android.testing.HiltAndroidTest
import io.mockk.coVerify
import kotlinx.coroutines.test.runTest
import org.junit.Test
import javax.inject.Inject

@HiltAndroidTest
class DeleteSiteLinkOfferUseCaseTest : UseCaseHiltTest() {

    @Inject
    lateinit var useCase: DeleteSiteLinkOfferUseCase

    @Test
    fun `removes sitelink channel from offer`() = runTest {
        val offer = OfferFixtures.dataOffer()

        useCase(offer)

        coVerify(exactly = 1) { TestFakes.offerRepository.removeChannelFromOffer(offer.id, "sitelink") }
    }
}