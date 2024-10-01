package com.example.bingwahybrid.data.repository

import com.example.bingwahybrid.data.dao.OfferDao
import com.example.bingwahybrid.data.models.Offer

class OfferRepository(private val offerDao: OfferDao) {
    suspend fun insertOffer(offer: Offer) {
        offerDao.insert(offer)
    }

    suspend fun getOfferByPrice(price: Int): Offer? {
        return offerDao.getOfferById(price.toString().hashCode())
    }

    suspend fun getAllOffers(): List<Offer> {
        return offerDao.getAllOffers()
    }

    suspend fun deleteOfferById(id: Int) {
        offerDao.deleteOfferById(id)
    }

    suspend fun updateOffer(offer: Offer) {
        offerDao.update(offer.id, offer.ussdCode, offer.name, offer.price, offer.validity)
    }
}