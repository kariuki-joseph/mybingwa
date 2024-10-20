package com.example.bingwahybrid.data.repository

import com.example.bingwahybrid.data.dao.OfferDao
import com.example.bingwahybrid.data.models.Offer
import com.example.bingwahybrid.data.models.OfferEntity
import com.example.bingwahybrid.data.models.Transaction
import com.example.bingwahybrid.data.models.TransactionDetails
import com.example.bingwahybrid.data.models.TransactionDetailsImpl
import com.example.bingwahybrid.data.models.TransactionEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flow
import java.util.UUID

class OfferRepository(private val offerDao: OfferDao) {
    private val _offers = MutableStateFlow<List<OfferEntity>>(emptyList())
    val offers: StateFlow<List<Offer>> get() = _offers

    suspend fun insertOffer(offer: OfferEntity) {
        offerDao.insert(offer)
    }

    suspend fun getOfferByPrice(price: Int): Offer? {
        return offerDao.getOfferById(price.toString().hashCode())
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
        offerDao.update(offer.id, offer.ussdCode, offer.name, offer.price)
        // update in list too
        _offers.value = _offers.value.map {
            if (it.id == offer.id) {
                OfferEntity(
                    id = offer.id,
                    ussdCode = offer.ussdCode,
                    name = offer.name,
                    price = offer.price,
                    type = offer.type
                )
            } else {
                it
            }
        }
    }
}