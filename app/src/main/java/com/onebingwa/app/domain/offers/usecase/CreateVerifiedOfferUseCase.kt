package com.onebingwa.app.domain.offers.usecase

import com.onebingwa.app.domain.offers.model.Offer
import com.onebingwa.app.domain.offers.model.OfferVerificationInfo
import com.onebingwa.app.domain.offers.repository.OfferRepository
import com.onebingwa.app.domain.offers.repository.OfferVerificationRepository
import javax.inject.Inject

class CreateVerifiedOfferUseCase @Inject constructor(
    private val offerRepository: OfferRepository,
    private val offerVerificationRepository: OfferVerificationRepository
) {
    suspend operator fun invoke(offer: Offer, verificationInfo: OfferVerificationInfo) {
        val verifiedOffer = offer.copy(isVerified = true)
        offerRepository.addOffer(verifiedOffer)
        offerVerificationRepository.save(verificationInfo)
    }
}
