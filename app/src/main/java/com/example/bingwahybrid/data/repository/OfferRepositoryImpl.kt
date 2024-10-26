package com.example.bingwahybrid.data.repository

import android.util.Log
import com.example.bingwahybrid.data.dao.OfferDao
import com.example.bingwahybrid.data.models.Offer
import com.example.bingwahybrid.data.models.OfferEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flow
import java.util.UUID

private const val TAG = "OfferRepositoryImpl"

class OfferRepositoryImpl(
    private val offerDao: OfferDao,
) : OfferRepository {
    private val _offers = MutableStateFlow<List<OfferEntity>>(emptyList())
    override val offers: StateFlow<List<Offer>> = _offers

    override suspend fun insertOffer(offer: Offer) {
        if (offer is OfferEntity) {
            offerDao.insert(offer)
            _offers.value += offer
        }
    }

    override suspend fun getOfferByPrice(price: Int): Offer? {
        return offerDao.getOfferByPrice(price)
    }

    override suspend fun getOfferById(id: UUID): Offer? {
        return offerDao.getOfferById(id)
    }

    override suspend fun getAllOffers() {
    try {
        val offers = offerDao.getAllOffers()
        _offers.value = offers
    } catch (e: Exception) {
        Log.e(TAG, "Error getting offers")
        _offers.value = emptyList()
    }
}

    override suspend fun deleteOffer(offer: Offer) {
        offerDao.deleteOfferById(offer.id)
        _offers.value = _offers.value.filter { it.id != offer.id }
    }


    override suspend fun updateOffer(updatedOffer: Offer) {
        if (updatedOffer is OfferEntity) {
            offerDao.update(updatedOffer)
            _offers.value = _offers.value.map {
                if (it.id == updatedOffer.id) updatedOffer else it
            }
        }
    }
}