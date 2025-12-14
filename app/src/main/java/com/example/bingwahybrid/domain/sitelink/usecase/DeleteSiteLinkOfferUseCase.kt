package com.example.bingwahybrid.domain.sitelink.usecase

import com.example.bingwahybrid.domain.offers.model.Offer
import com.example.bingwahybrid.domain.offers.repository.OfferRepository
import javax.inject.Inject

class DeleteSiteLinkOfferUseCase @Inject constructor(
    private val offerRepository: OfferRepository
) {
    suspend operator fun invoke(offer: Offer) {
        offerRepository.removeChannelFromOffer(offer.id, "sitelink")
    }
}