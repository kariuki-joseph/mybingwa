package com.example.bingwahybrid.domain.sitelink.usecase

import android.util.Log
import com.example.bingwahybrid.domain.model.Offer
import com.example.bingwahybrid.domain.sitelink.model.SiteLink
import com.example.bingwahybrid.domain.offers.repository.OfferRepository
import com.example.bingwahybrid.domain.sitelink.repository.SiteLinkRepository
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
            
            localOffers.map { offerRepository.updateOffer(it.copy(isSiteLinked = false)) }

            syncTagBasedOffers(siteLinkOffers, localOffers)
            syncIdBasedOffers(siteLinkOffers, localOffers)

        } catch (e: Exception) {
            Log.e(TAG, "syncSiteLinkOffers", e)
            throw e
        }
    }


    private suspend fun syncTagBasedOffers(siteLinkOffers: List<Offer>, localOffers: List<Offer>) {
        val siteLinkTagOffers = siteLinkOffers.filter { it.tag != null }
        val localTagOffers = localOffers.filter { it.tag != null }

        val offersToDelete = mutableListOf<Offer>()
        val offersToAdd = mutableSetOf<Offer>()

        siteLinkTagOffers.forEach { siteLinkOffer ->
            val matchingLocalOffer = localTagOffers.find { it.tag == siteLinkOffer.tag }

            if (matchingLocalOffer == null) {
                offersToDelete.add(siteLinkOffer)
            } else {
                if (matchingLocalOffer.id != siteLinkOffer.id) {
                    // delete SiteLink offer with this tag.
                    offersToDelete.add(siteLinkOffer)
                    offersToAdd.add(matchingLocalOffer)
                } else {
                    offerRepository.updateOffer(matchingLocalOffer.copy(isSiteLinked = true))
                }
            }
        }

        // Correctly delete offers that are no longer synced (using the Set)
        offersToDelete.forEach { offer -> siteLinkRepository.deleteSiteLinkOffer(offer) }

        offersToAdd.forEach { offer ->
            siteLinkRepository.addSiteLinkOffer(offer)
            offerRepository.updateOffer(offer.copy(isSiteLinked = true))
        }
    }


    private suspend fun syncIdBasedOffers(siteLinkOffers: List<Offer>, localOffers: List<Offer>) {
        val siteLinkIdOffers = siteLinkOffers.filter { it.tag == null }
        val localIdOffers = localOffers.filter { it.tag == null }

        siteLinkIdOffers.forEach { siteLinkOffer ->
            val matchingLocalOffer = localIdOffers.find { it.id == siteLinkOffer.id }

            if (matchingLocalOffer != null) { // Found a match
                val offerToUpdate =
                    matchingLocalOffer.copy(isSiteLinked = true) // Online takes priority
                offerRepository.updateOffer(offerToUpdate)
                Log.d(TAG, "ID-based offer synced: $offerToUpdate")

            } else { // No match found locally, add the online offer
                val newOffer = siteLinkOffer.copy(isSiteLinked = true)
                offerRepository.addOffer(newOffer)
                Log.d(TAG, "ID-based offer added: $newOffer")
            }
        }
    }
}