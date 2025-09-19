package com.example.bingwahybrid.domain.offers.usecase

import com.example.bingwahybrid.domain.offers.model.Offer
import com.example.bingwahybrid.domain.sitelink.repository.SiteLinkRepository
import javax.inject.Inject

private const val TAG = "AddSiteLinkOfferUseCase"

class AddSiteLinkOfferUseCase @Inject constructor(
    private val siteLinkRepository: SiteLinkRepository
) {
    suspend operator fun invoke(offer: Offer) {
        try {
            siteLinkRepository.addSiteLinkOffer(offer)
        } catch (e: Exception) {
            e.printStackTrace()
            throw e
        }
    }
}