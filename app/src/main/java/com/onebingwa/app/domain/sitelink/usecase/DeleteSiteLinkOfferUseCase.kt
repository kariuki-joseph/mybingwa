package com.onebingwa.app.domain.sitelink.usecase

import com.onebingwa.app.domain.offers.model.Offer
import com.onebingwa.app.domain.offers.repository.OfferRepository
import javax.inject.Inject

class DeleteSiteLinkOfferUseCase @Inject constructor(
    private val offerRepository: OfferRepository
) {
    suspend operator fun invoke(offer: Offer) {
        offerRepository.removeChannelFromOffer(offer.id, "sitelink")
    }
}