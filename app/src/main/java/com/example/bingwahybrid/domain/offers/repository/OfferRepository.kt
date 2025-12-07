package com.example.bingwahybrid.domain.offers.repository

import com.example.bingwahybrid.domain.offers.model.Offer
import kotlinx.coroutines.flow.Flow
import java.util.UUID

interface OfferRepository {
    val offers: Flow<List<Offer>>
    suspend fun addOffer(offer: Offer)
    suspend fun remoteSync(offer: Offer)
    suspend fun deleteRemoteOffer(offerId: UUID)
    suspend fun getAllOffers(): List<Offer>
    suspend fun getMyOnlineOffers(): List<Offer>
    suspend fun getOfferByPrice(price: Int): Offer?
    suspend fun getDirtyOffers(): List<Offer>
    suspend fun markOfferAsClean(id: UUID)
    suspend fun getOfferById(id: UUID): Offer?
    suspend fun deleteOffer(offer: Offer)
    suspend fun deleteOfferById(offerId: UUID)
    suspend fun updateOffer(updatedOffer: Offer): Offer
    fun createSubscriptionOffer(amount: Int): Offer
}