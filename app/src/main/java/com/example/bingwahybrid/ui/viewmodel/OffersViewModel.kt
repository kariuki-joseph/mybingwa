package com.example.bingwahybrid.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bingwahybrid.data.enums.OfferType
import com.example.bingwahybrid.data.models.Offer
import com.example.bingwahybrid.data.models.OfferDetails
import com.example.bingwahybrid.data.models.OfferEntity
import com.example.bingwahybrid.data.repository.OfferRepository
import com.example.bingwahybrid.utils.NavigationManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class OffersViewModel @Inject constructor(
    private val offerRepository: OfferRepository
): ViewModel() {

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage


    val offers: StateFlow<List<Offer>> = offerRepository.offers

    private val _selectedOffer = MutableStateFlow<Offer?>(null)

    private val _offerDetails = MutableStateFlow(OfferDetails())
    val offerDetails: StateFlow<OfferDetails> = _offerDetails

    init {
        getAllOffers()
    }

    private fun getAllOffers(){
        viewModelScope.launch {
            offerRepository.getAllOffers()
        }
    }

    fun getOfferById(offerId: UUID) {
        val offer = offers.value.find { it.id == offerId }
        _selectedOffer.value = offer
        offer?.let {
            _offerDetails.value = OfferDetails(
                offerName = it.name,
                ussdCode = it.ussdCode,
                price = it.price.toString()
            )
        }
    }

    fun updateOfferDetails(newDetails: OfferDetails) {
        _offerDetails.value = newDetails
    }

    fun saveOffer() {
        val newOffer = OfferEntity(
            id = UUID.randomUUID(),
            name = _offerDetails.value.offerName,
            ussdCode = _offerDetails.value.ussdCode,
            price = _offerDetails.value.price.toIntOrNull() ?: 0,
            type = OfferType.DATA
        )

        viewModelScope.launch {
            offerRepository.insertOffer(newOffer)
            // show message
            _snackbarMessage.value = "Offer added successfully"
            clearOfferFields()
            getAllOffers() // Refresh the offers list
        }
    }

    fun updateOffer() {
        val updatedOffer = _selectedOffer.value?.let {
            OfferEntity(
                id = it.id,
                name = _offerDetails.value.offerName,
                ussdCode = _offerDetails.value.ussdCode,
                price = _offerDetails.value.price.toIntOrNull() ?: 0,
                type = it.type
            )
        }
        updatedOffer?.let {
            viewModelScope.launch {
                offerRepository.updateOffer(it)
                // show message
                _snackbarMessage.value = "Offer updated successfully"
                NavigationManager.back()
                getAllOffers() // Refresh the offers list
            }
        }
    }

    private fun clearOfferFields() {
        _offerDetails.value = OfferDetails()
    }

    fun deleteOffer(){
        _selectedOffer.value?.let {
            viewModelScope.launch {
                offerRepository.deleteOfferById(it.id)
                // show message
                _snackbarMessage.value = "Offer deleted successfully"
                NavigationManager.back()
                getAllOffers() // Refresh the offers list
            }
        }
    }

    fun resetSnackbarMessage() {
        _snackbarMessage.value = null
    }
}