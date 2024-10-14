package com.example.bingwahybrid.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bingwahybrid.data.enums.OfferType
import com.example.bingwahybrid.data.models.Offer
import com.example.bingwahybrid.data.models.OfferDetails
import com.example.bingwahybrid.data.enums.OfferAction
import com.example.bingwahybrid.data.models.OfferEntity
import com.example.bingwahybrid.data.repository.OfferRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class OffersViewModel @Inject constructor(
    private val offerRepository: OfferRepository
): ViewModel() {

    private val _offers = MutableStateFlow<List<Offer>>(emptyList())
    val offers: StateFlow<List<Offer>> = _offers

    private val _selectedOfferType = MutableStateFlow<OfferType?>(null)
    val selectedOfferType: StateFlow<OfferType?> = _selectedOfferType

    private val _selectedAction = MutableStateFlow<OfferAction?>(null)
    val selectedAction: StateFlow<OfferAction?> = _selectedAction

    private val _selectedOffer = MutableStateFlow<Offer?>(null)

    private val _offerDetails = MutableStateFlow(OfferDetails())
    val offerDetails: StateFlow<OfferDetails> = _offerDetails

    val filteredOffers: StateFlow<List<Offer>> = _selectedOfferType.map { selectedType ->
        if (selectedType == null) {
            _offers.value
        } else {
            _offers.value.filter { it.type == selectedType }
        }
    }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())


    init {
        getAllOffers()
        // init the selected offer type to the first one
        _selectedOfferType.value = OfferType.entries.first()
    }

    private fun getAllOffers(){
        viewModelScope.launch {
            offerRepository.getAllOffers().collect {
                _offers.value = it
            }
        }
    }

    fun onSelectOffer(offerType: OfferType?){
        _selectedOfferType.value = offerType
    }

    fun setAction(action: OfferAction?){
        _selectedAction.value = action
    }

    fun onEditClick(offer: Offer) {
        _selectedOffer.value = offer
        _offerDetails.value = OfferDetails(
            ussdCode = offer.ussdCode,
            offerName = offer.name,
            price = offer.price.toString()
        )
        setAction(OfferAction.ACTION_EDIT)
    }

    fun updateOfferDetails(newDetails: OfferDetails) {
        _offerDetails.value = newDetails
    }

    fun saveOffer() {
        val newOffer = OfferEntity(
            id = offerDetails.value.price.hashCode(),
            name = _offerDetails.value.offerName,
            ussdCode = _offerDetails.value.ussdCode,
            price = _offerDetails.value.price.toIntOrNull() ?: 0,
            type = _selectedOfferType.value ?: OfferType.DATA
        )
        viewModelScope.launch {
            offerRepository.insertOffer(newOffer)
            getAllOffers() // Refresh the offers list
            onDismissAddOffer() // Dismiss the add offer sheet
            onSelectOffer(_selectedOfferType.value) // re-apply the filter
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
                getAllOffers() // Refresh the offers list
                onDismissAddOffer() // Dismiss the edit offer sheet
            }
        }
    }

    fun onDismissAddOffer() {
        _selectedAction.value = null
        clearOfferFields()
    }

    fun onDismissEditOffer() {
        _selectedOffer.value = null
        setAction(null)
        clearOfferFields()
    }

    private fun clearOfferFields() {
        _offerDetails.value = OfferDetails()
    }

    fun deleteOffer(){
        _selectedOffer.value?.let {
            viewModelScope.launch {
                offerRepository.deleteOfferById(it.id)
                getAllOffers() // Refresh the offers list
                onDismissEditOffer() // Dismiss the edit offer sheet
            }
        }
    }

}