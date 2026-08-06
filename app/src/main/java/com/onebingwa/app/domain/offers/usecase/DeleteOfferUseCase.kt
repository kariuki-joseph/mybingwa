package com.onebingwa.app.domain.offers.usecase

import com.onebingwa.app.domain.offers.model.Offer
import com.onebingwa.app.domain.offers.repository.OfferRepository
import com.onebingwa.app.domain.offers.repository.OfferVerificationRepository
import javax.inject.Inject

class DeleteOfferUseCase @Inject constructor(
    private val offerRepository: OfferRepository,
    private val offerVerificationRepository: OfferVerificationRepository
) {
    suspend operator fun invoke(offer: Offer) {
        if (offer.isVerified) {
            offerVerificationRepository.deleteByOfferId(offer.id)
        }
        offerRepository.deleteOffer(offer)
    }
}