package com.example.bingwahybrid.data.repository

import com.example.bingwahybrid.data.dao.OfferDao
import com.example.bingwahybrid.data.models.Offer
import com.example.bingwahybrid.data.models.OfferEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.util.UUID

class OfferRepository(private val offerDao: OfferDao) {
    private val _offers = MutableStateFlow<List<OfferEntity>>(emptyList())
    val offers: StateFlow<List<Offer>> get() = _offers

    suspend fun insertOffer(offer: OfferEntity) {
        offerDao.insert(offer)
    }

    suspend fun getOfferByPrice(price: Int): Offer? {
        return offerDao.getOfferByPrice(price)
    }

    suspend fun getAllOffers() {
        val offers = offerDao.getAllOffers()
        _offers.value = offers
    }

    suspend fun deleteOfferById(id: UUID) {
        offerDao.deleteOfferById(id)
        // delete from list too
        _offers.value = _offers.value.filter { it.id != id }
    }

    suspend fun updateOffer(offer: Offer) {
        val updatedOffer =  OfferEntity(
            id = offer.id,
            ussdCode = offer.ussdCode,
            name = offer.name,
            price = offer.price,
            type = offer.type
        )

        if(offer is OfferEntity) {
            offerDao.update(updatedOffer)
        }

        _offers.value = _offers.value.map {
            if (it.id == offer.id) {
                updatedOffer
            } else {
                it
            }
        }
    }
}