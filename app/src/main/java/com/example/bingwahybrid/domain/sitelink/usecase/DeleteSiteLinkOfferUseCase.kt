package com.example.bingwahybrid.domain.sitelink.usecase

import android.util.Log
import com.example.bingwahybrid.domain.offers.model.Offer
import com.example.bingwahybrid.domain.sitelink.repository.SiteLinkRepository
import javax.inject.Inject

private const val TAG = "DeleteSiteLinkOfferUseCase"

class DeleteSiteLinkOfferUseCase @Inject constructor(
    private val siteLinkRepository: SiteLinkRepository
) {
    suspend operator fun invoke(offer: Offer) {
        try {
            siteLinkRepository.deleteSiteLinkOffer(offer)
        } catch (e: Exception) {
            Log.e(TAG, e.message.toString())
            e.printStackTrace()
            throw e
        }
    }
}