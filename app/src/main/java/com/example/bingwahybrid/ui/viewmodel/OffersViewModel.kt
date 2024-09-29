package com.example.bingwahybrid.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bingwahybrid.data.models.Offer
import com.example.bingwahybrid.data.repository.OfferRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

class OffersViewModel @Inject constructor(private val offerRepository: OfferRepository): ViewModel() {
    private val _offers = MutableStateFlow<List<Offer>>(emptyList())
    val offers: StateFlow<List<Offer>> = _offers

    init {
        loadOffers()
    }

    private fun loadOffers(){
        viewModelScope.launch {
            _offers.value = offerRepository.getAllOffers()
        }
    }

    fun addOffer(ussdCode: String, offerName: String, validity: String, price: Int){
        viewModelScope.launch {
            val offerId = price.toString().hashCode()
            val offer = Offer(offerId, ussdCode, offerName, price, validity)
            offerRepository.insertOffer(offer)
            loadOffers()
        }
    }

    fun deleteOffer(offer: Offer){
        viewModelScope.launch {
            offerRepository.deleteOfferById(offer.id)
            loadOffers()
        }
    }

    fun updateOffer(offer: Offer){
        viewModelScope.launch {
            offerRepository.updateOffer(offer)
            loadOffers()
        }
    }
}