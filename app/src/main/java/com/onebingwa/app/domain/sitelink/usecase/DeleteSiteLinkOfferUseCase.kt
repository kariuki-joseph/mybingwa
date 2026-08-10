package com.onebingwa.app.domain.sitelink.usecase

import com.onebingwa.app.offers.domain.model.Offer
import com.onebingwa.app.offers.domain.port.outbound.OfferStorePort
import javax.inject.Inject

class DeleteSiteLinkOfferUseCase @Inject constructor(
    private val offerRepository: OfferStorePort
) {
    suspend operator fun invoke(offer: Offer) {
        offerRepository.removeChannelFromOffer(offer.id, "sitelink")
    }
}