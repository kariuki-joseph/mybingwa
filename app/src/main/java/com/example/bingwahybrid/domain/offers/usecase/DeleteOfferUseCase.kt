package com.example.bingwahybrid.domain.offers.usecase

import com.example.bingwahybrid.domain.offers.model.Offer
import com.example.bingwahybrid.domain.offers.repository.OfferRepository
import com.example.bingwahybrid.domain.offers.repository.OfferVerificationRepository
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