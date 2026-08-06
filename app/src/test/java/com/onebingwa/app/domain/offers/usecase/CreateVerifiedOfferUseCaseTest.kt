package com.onebingwa.app.domain.offers.usecase

import com.onebingwa.app.domain.offers.model.OfferVerificationInfo
import com.onebingwa.app.domain.offers.model.VerifiedOfferStep
import com.onebingwa.app.domain.offers.enums.InputMode
import com.onebingwa.app.domain.offers.enums.StepType
import com.onebingwa.app.testutil.TestFakes
import com.onebingwa.app.testutil.UseCaseHiltTest
import com.onebingwa.app.testutil.fixtures.OfferFixtures
import dagger.hilt.android.testing.HiltAndroidTest
import io.mockk.coVerify
import io.mockk.coVerifyOrder
import kotlinx.coroutines.test.runTest
import org.junit.Test
import javax.inject.Inject

@HiltAndroidTest
class CreateVerifiedOfferUseCaseTest : UseCaseHiltTest() {

    @Inject
    lateinit var useCase: CreateVerifiedOfferUseCase

    @Test
    fun `saves verified offer and verification info`() = runTest {
        val offer = OfferFixtures.dataOffer()
        val verificationInfo = OfferVerificationInfo(
            offerId = offer.id,
            code = offer.ussdCode,
            version = 1,
            steps = listOf(
                VerifiedOfferStep(type = StepType.INPUT, inputMode = InputMode.STATIC, inputValue = "0712345678"),
            ),
        )

        useCase(offer, verificationInfo)

        coVerifyOrder {
            TestFakes.offerRepository.addOffer(offer.copy(isVerified = true))
            TestFakes.offerVerificationRepository.save(verificationInfo)
        }
    }
}
