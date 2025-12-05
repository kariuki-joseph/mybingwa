package com.example.bingwahybrid.domain.offers.repository

import com.example.bingwahybrid.domain.offers.model.Offer
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import java.util.UUID

interface OfferRepository {
    val offers: Flow<List<Offer>>

    suspend fun addOffer(offer: Offer)

    suspend fun addRemoteOffer(offer: Offer)
    suspend fun getAllOffers(): List<Offer>

    suspend fun getMyOnlineOffers(): List<Offer>

    suspend fun getOfferByPrice(price: Int): Offer?

    suspend fun getDirtyOffers(): List<Offer>

    suspend fun getOfferById(id: UUID): Offer?

    suspend fun deleteOffer(offer: Offer)

    suspend fun deleteOfferById(offerId: UUID)

    suspend fun updateOffer(updatedOffer: Offer): Offer

    fun createSubscriptionOffer(amount: Int): Offer
}