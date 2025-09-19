package com.example.bingwahybrid.domain.offers.repository

import com.example.bingwahybrid.domain.offers.enums.OfferType
import kotlinx.coroutines.flow.MutableStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SharedOffersRepository @Inject constructor() {
    private val _offerTypeToAdd = MutableStateFlow(OfferType.DATA)

    fun setOfferTypeToAdd(offerType: OfferType) {
        _offerTypeToAdd.value = offerType
    }

    fun getOfferTypeToAdd(): OfferType {
        return _offerTypeToAdd.value
    }
}