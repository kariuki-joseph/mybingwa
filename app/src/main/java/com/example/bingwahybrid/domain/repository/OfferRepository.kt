package com.example.bingwahybrid.domain.repository

import com.example.bingwahybrid.domain.model.Offer
import kotlinx.coroutines.flow.StateFlow
import java.util.UUID

interface OfferRepository {
    val offers: StateFlow<List<Offer>>

    suspend fun insertOffer(offer: Offer)

    suspend fun getAllOffers()

    suspend fun getOfferByPrice(price: Int): Offer?

    suspend fun getOfferById(id: UUID): Offer?

    suspend fun deleteOffer(offer: Offer)

    suspend fun updateOffer(updatedOffer: Offer)
}
