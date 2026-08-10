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
import com.onebingwa.app.offers.domain.model.VerifiedOfferStep
import com.onebingwa.app.offers.domain.port.outbound.OfferStorePort
import com.onebingwa.app.offers.domain.port.outbound.OfferVerificationPort
import com.onebingwa.app.testutil.fixtures.OfferFixtures
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.coVerifyOrder
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Test
import java.util.UUID

class OffersAdapterTest {

    private val offerStore = mockk<OfferStorePort>(relaxed = true)
    private val offerVerification = mockk<OfferVerificationPort>(relaxed = true)
    private val adapter = OffersAdapter(
        offerStore = offerStore,
        offerVerification = offerVerification,
        settingsRepository = mockk<SettingsRepository>(relaxed = true),
        getOrCreateCustomerUseCase = mockk<GetOrCreateCustomerUseCase>(relaxed = true),
        dialUssdUseCase = mockk<DialUssdUseCase>(relaxed = true),
        observeTransactionStatusUseCase = mockk<ObserveTransactionStatusUseCase>(relaxed = true),
        offerSession = mockk<OfferSession>(relaxed = true),
    )

    @Test
    fun `createVerified saves offer and verification`() = runTest {
        val offer = OfferFixtures.dataOffer()
        val verificationInfo = OfferVerificationInfo(
            offerId = offer.id,
            code = offer.ussdCode,
            version = 1,
            steps = listOf(
                VerifiedOfferStep(type = StepType.INPUT, inputMode = InputMode.STATIC, inputValue = "0712345678"),
            ),
        )

        adapter.createVerified(offer, verificationInfo)

        coVerifyOrder {
            offerStore.addOffer(offer.copy(isVerified = true))
            offerVerification.save(verificationInfo)
        }
    }

    @Test
    fun `deleteOffer removes verification before offer when verified`() = runTest {
        val offer = OfferFixtures.verifiedDataOffer()

        adapter.deleteOffer(offer)

        coVerifyOrder {
            offerVerification.deleteByOfferId(offer.id)
            offerStore.deleteOffer(offer)
        }
    }

    @Test
    fun `deleteOffer skips verification when not verified`() = runTest {
        val offer = OfferFixtures.dataOffer()

        adapter.deleteOffer(offer)

        coVerify(exactly = 0) { offerVerification.deleteByOfferId(any()) }
        coVerify(exactly = 1) { offerStore.deleteOffer(offer) }
    }

    @Test
    fun `syncSavedVerifiedOffers updates remote fields but keeps local name and price`() = runTest {
        val localId = UUID.randomUUID()
        val local = OfferFixtures.create(
            id = localId,
            name = "My sell name",
            ussdCode = "*180*5*1#",
            price = 55,
            type = OfferType.DATA,
            isVerified = true,
        )
        val localVerification = OfferVerificationInfo(
            offerId = localId,
            code = "250mbs.544",
            version = 1,
            maxPagination = 3,
            steps = listOf(
                VerifiedOfferStep(type = StepType.INPUT, inputMode = InputMode.STATIC, inputValue = "1"),
            ),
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
                VerifiedOfferStep(type = StepType.INPUT, inputMode = InputMode.STATIC, inputValue = "2"),
                VerifiedOfferStep(type = StepType.SELECT, pattern = "OK"),
            ),
        )

        coEvery { offerStore.getVerifiedOffers() } returns listOf(remoteOffer to remoteVerification)
        coEvery { offerStore.getAllOffers() } returns listOf(local)
        coEvery { offerVerification.findByOfferId(localId) } returns localVerification

        adapter.syncSavedVerifiedOffers(offerCode = "250mbs.544")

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
                remoteVerification.copy(offerId = localId),
            )
        }
    }
}
