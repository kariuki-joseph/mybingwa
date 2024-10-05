package com.example.bingwahybrid.data.repository

import com.example.bingwahybrid.data.dao.OfferDao
import com.example.bingwahybrid.data.models.Offer
import com.example.bingwahybrid.data.models.OfferEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class OfferRepository(private val offerDao: OfferDao) {
    suspend fun insertOffer(offer: OfferEntity) {
        offerDao.insert(offer)
    }

    suspend fun getOfferByPrice(price: Int): Offer? {
        return offerDao.getOfferById(price.toString().hashCode())
    }

    suspend fun getAllOffers(): Flow<List<Offer>> {
        return flow { emit(offerDao.getAllOffers()) }
    }

    suspend fun deleteOfferById(id: Int) {
        offerDao.deleteOfferById(id)
    }

    suspend fun updateOffer(offer: Offer) {
        offerDao.update(offer.id, offer.ussdCode, offer.name, offer.price, offer.validity)
    }
}