package com.example.bingwahybrid.domain.usecase.sitelink

import android.util.Log
import com.example.bingwahybrid.domain.model.SiteLink
import com.example.bingwahybrid.domain.repository.OfferRepository
import com.example.bingwahybrid.domain.repository.SiteLinkRepository
import javax.inject.Inject

private const val TAG = "SyncSiteLinkOffersUseCase"

class SyncSiteLinkOffersUseCase @Inject constructor(
    private val siteLinkRepository: SiteLinkRepository,
    private val offerRepository: OfferRepository,
) {
    suspend operator fun invoke(siteLink: SiteLink) {
        try {
            val siteLinkOffers = siteLinkRepository.getSiteLinkOffers(siteLink)
            val localOffers = offerRepository.getAllOffers()

            // Split the offers into two sets: one with tags, and one without
            val siteLinkDefaultOffers = siteLinkOffers.filter { it.tag != null }.toSet()
            val otherSiteLinkOffers = siteLinkOffers.filter { it.tag == null }.toSet()

            // Process default offers (with tags)
            siteLinkDefaultOffers.forEach { offer ->
                val localDefaultOffer = localOffers.find { it.tag == offer.tag }
                if (localDefaultOffer != null) {
                    Log.d(TAG, "Local offer that is online found $localDefaultOffer")

                    if (offer.id != localDefaultOffer.id) {
                        siteLinkRepository.deleteSiteLinkOffer(offer)
                        siteLinkRepository.addSiteLinkOffer(localDefaultOffer)
                    }

                    offerRepository.updateOffer(offer.copy(isSiteLinked = true))
                } else {
                    offerRepository.addOffer(offer.copy(isSiteLinked = true))
                }
            }

            // Process offers without tags, using IDs for matching
            otherSiteLinkOffers.forEach { offer ->
                Log.d(TAG, "processing siteLink offer without tag: $offer")
                val localOffer = localOffers.find { it.id == offer.id }
                if (localOffer != null) {
                    offerRepository.updateOffer(offer.copy(isSiteLinked = true))
                } else {
                    offerRepository.addOffer(offer.copy(isSiteLinked = true))
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "syncSiteLinkOffers", e)
            throw e
        }
    }
}