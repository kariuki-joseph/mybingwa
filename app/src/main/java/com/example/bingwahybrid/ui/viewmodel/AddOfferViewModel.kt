package com.example.bingwahybrid.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bingwahybrid.data.models.OfferEntity
import com.example.bingwahybrid.data.repository.OfferRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AddOfferViewModel @Inject constructor(
    private val offerRepository: OfferRepository
) : ViewModel() {
    val validityOptions = listOf("Midnight", "Daily", "Weekly", "Monthly")

    private val _ussdCode = MutableStateFlow("")
    val ussdCode: StateFlow<String> = _ussdCode

    private val _offerName = MutableStateFlow("")
    val offerName: StateFlow<String> = _offerName

    private val _validity = MutableStateFlow("Midnight")
    val validity: StateFlow<String> = _validity

    private val _price = MutableStateFlow("")
    val price: StateFlow<String> = _price

    fun updateUssdCode(ussdCode: String) {
        _ussdCode.value = ussdCode
    }

    fun updateOfferName(offerName: String) {
        _offerName.value = offerName
    }

    fun updateValidity(validity: String) {
        _validity.value = validity
    }

    fun updatePrice(price: String) {
        _price.value = price
    }

    fun saveOffer() {
        viewModelScope.launch {
            try {
                val offerId = price.value.hashCode()
                val offer = OfferEntity(id=offerId,  name = offerName.value, ussdCode = ussdCode.value, price =  price.value.toInt(), validity = validity.value)
                offerRepository.insertOffer(offer)
            } catch (e: Exception) {
                // Handle the exception, e.g., log it or show a message to the user
            }
        }
    }
}