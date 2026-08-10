package com.onebingwa.app.domain.statistics.usecase

import com.onebingwa.app.offers.domain.enums.OfferTag
import com.onebingwa.app.offers.domain.enums.OfferType
import com.onebingwa.app.testutil.TestFakes
import com.onebingwa.app.testutil.UseCaseHiltTest
import com.onebingwa.app.testutil.fixtures.OfferFixtures
import dagger.hilt.android.testing.HiltAndroidTest
import io.mockk.coEvery
import io.mockk.coVerify
import kotlinx.coroutines.test.runTest
import org.junit.Test
import javax.inject.Inject

@HiltAndroidTest
class IncrementAgentCommissionUseCaseTest : UseCaseHiltTest() {

    @Inject
    lateinit var useCase: IncrementAgentCommissionUseCase

    @Test
    fun `adds commission for tagged data offers`() = runTest {
        val offer = OfferFixtures.dataOffer().copy(tag = OfferTag.OFFER_1, type = OfferType.DATA)
        coEvery { TestFakes.agentCommissionRepository.getCommissionForOffer(offer) } returns 5.0

        useCase(offer)

        coVerify(exactly = 1) { TestFakes.agentCommissionRepository.addCommission(any()) }
    }

    @Test
    fun `skips commission when offer has no tag`() = runTest {
        val offer = OfferFixtures.dataOffer().copy(tag = null)

        useCase(offer)

        coVerify(exactly = 0) { TestFakes.agentCommissionRepository.addCommission(any()) }
    }

    @Test
    fun `skips commission for non-data offers`() = runTest {
        val offer = OfferFixtures.voiceOffer().copy(tag = OfferTag.OFFER_1)

        useCase(offer)

        coVerify(exactly = 0) { TestFakes.agentCommissionRepository.addCommission(any()) }
    }
}
