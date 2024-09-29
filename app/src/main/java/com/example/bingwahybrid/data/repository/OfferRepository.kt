package com.example.bingwahybrid.data.repository

import com.example.bingwahybrid.data.dao.OfferDao
import com.example.bingwahybrid.data.models.Offer

class OfferRepository(private val offerDao: OfferDao) {
    suspend fun getOfferByPrice(price: Int): Offer? {
        return offerDao.getOfferByPrice(price)
    }
}