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
class EditOfferViewModel @Inject constructor(
    private val offerRepository: OfferRepository
) : ViewModel() {
    private val _originalOffer = MutableStateFlow<OfferEntity>(OfferEntity(0, "", "", 0, ""))
    val originalOffer: StateFlow<OfferEntity> = _originalOffer

    val validityOptions = listOf("Midnight", "Daily", "Weekly", "Monthly")

    private val _ussdCode = MutableStateFlow("")
    val ussdCode: StateFlow<String> = _ussdCode

    private val _offerName = MutableStateFlow("")
    val offerName: StateFlow<String> = _offerName

    private val _validity = MutableStateFlow("Midnight")
    val validity: StateFlow<String> = _validity

    private val _price = MutableStateFlow(0)
    val price: StateFlow<Int> = _price

    fun updateUssdCode(ussdCode: String) {
        _ussdCode.value = ussdCode
    }

    fun updateOfferName(offerName: String) {
        _offerName.value = offerName
    }

    fun updateValidity(validity: String) {
        _validity.value = validity
    }

    fun updatePrice(price: Int) {
        _price.value = price
    }

    fun setOfferToEdit(offer: OfferEntity){
        _originalOffer.value = offer

        _ussdCode.value = offer.ussdCode
        _offerName.value = offer.name
        _validity.value = offer.validity
        _price.value = offer.price
    }

    fun updateOffer() {
        viewModelScope.launch {
            try {
                val offerId = _originalOffer.value.id
                val offer = OfferEntity(offerId, ussdCode.value, offerName.value, price.value, validity.value)
                offerRepository.updateOffer(offer)
            } catch (e: Exception) {
                // Handle the exception, e.g., log it or show a message to the user
            }
        }
    }

    fun deleteOffer(offerId: Int) {
        viewModelScope.launch {
            offerRepository.deleteOfferById(offerId)
        }
    }
}