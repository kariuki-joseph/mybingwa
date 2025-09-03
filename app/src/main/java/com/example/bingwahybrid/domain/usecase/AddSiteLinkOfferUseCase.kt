package com.example.bingwahybrid.domain.usecase

import android.util.Log
import com.example.bingwahybrid.domain.model.Offer
import com.example.bingwahybrid.domain.offers.repository.OfferRepository
import com.example.bingwahybrid.domain.sitelink.repository.SiteLinkRepository
import javax.inject.Inject

private const val TAG = "AddSiteLinkOfferUseCase"

class AddSiteLinkOfferUseCase @Inject constructor(
    private val siteLinkRepository: SiteLinkRepository,
    private val offerRepository: OfferRepository
) {
    suspend operator fun invoke(offer: Offer) {
        try {
            siteLinkRepository.addSiteLinkOffer(offer)
            offerRepository.updateOffer(offer.copy(isSiteLinked = true))
        } catch (e: Exception) {
            Log.e(TAG, e.message.toString())
            offerRepository.updateOffer(offer.copy(isSiteLinked = false))
            e.printStackTrace()
            throw e
        }
    }
}