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
class OffersViewModel @Inject constructor(
    private val offerRepository: OfferRepository
): ViewModel() {
    private val _offers = MutableStateFlow<List<OfferEntity>>(emptyList())
    val offers: StateFlow<List<OfferEntity>> = _offers

    private val _isAddOffer = MutableStateFlow(false)
    val isAddOffer: StateFlow<Boolean> = _isAddOffer

    init {
        loadOffers()
    }

    private fun loadOffers(){
        viewModelScope.launch {
            _offers.value = offerRepository.getAllOffers()
        }
    }

    fun deleteOffer(offer: OfferEntity){
        viewModelScope.launch {
            offerRepository.deleteOfferById(offer.id)
            loadOffers()
        }
    }

    fun updateOffer(offer: OfferEntity){
        viewModelScope.launch {
            offerRepository.updateOffer(offer)
            loadOffers()
        }
    }

    fun onAllClick() {
        // Handle All click
    }

    fun onDataClick() {
        // Handle Data click
    }

    fun onAirtimeClick() {
        // Handle Airtime click
    }

    fun onEditClick(offer: OfferEntity) {
        // Handle Edit click
    }

    fun onAddClick() {
        _isAddOffer.value = true
    }

    fun onCloseAddOffer() {
        _isAddOffer.value = false
    }
}