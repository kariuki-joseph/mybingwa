package com.example.bingwahybrid.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bingwahybrid.data.models.Offer
import com.example.bingwahybrid.data.repository.OfferRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class AddOfferViewModel(private val offerRepository: OfferRepository): ViewModel() {
    val validityOptions = listOf("Midnight", "Daily", "Weekly", "Monthly")

    private val _ussdCode = MutableStateFlow("")
    val ussdCode: StateFlow<String> = _ussdCode

    private val _offerName = MutableStateFlow("")
    val offerName: StateFlow<String> = _offerName

    private val _validity = MutableStateFlow("Midnight")
    val validity: StateFlow<String> = _validity

    private val _price = MutableStateFlow(0)
    val price: StateFlow<Int> = _price


    fun updateUssdCode(ussdCode: String){
        _ussdCode.value = ussdCode
    }

    fun updateOfferName(offerName: String){
        _offerName.value = offerName
    }

    fun updateValidity(validity: String){
        _validity.value = validity
    }

    fun updatePrice(price: Int){
        _price.value = price
    }

    fun saveOffer(){
        viewModelScope.launch {
            val offerId = price.value.toString().hashCode()
            val offer = Offer(offerId, ussdCode.value, offerName.value, price.value, validity.value)
            offerRepository.insertOffer(offer)
        }
    }
}