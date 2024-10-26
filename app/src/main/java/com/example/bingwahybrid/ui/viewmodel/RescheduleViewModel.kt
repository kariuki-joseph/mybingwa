package com.example.bingwahybrid.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bingwahybrid.data.models.Offer
import com.example.bingwahybrid.data.repository.OfferRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RescheduleViewModel @Inject constructor(
    private val offerRepository: OfferRepository,
) : ViewModel() {
    val offers: StateFlow<List<Offer>> = offerRepository.offers

    private val _selectedOffer = MutableStateFlow<Offer?>(null)
    val selectedOffer: StateFlow<Offer?> = _selectedOffer.asStateFlow()

    private val _dateTime = MutableStateFlow<Long?>(null)
    val dateTime: StateFlow<Long?> = _dateTime.asStateFlow()

    private val _autoRepeat = MutableStateFlow(false)
    val autoRepeat: StateFlow<Boolean> = _autoRepeat.asStateFlow()

    init {
        loadOffers()
    }

    private fun loadOffers() {
        viewModelScope.launch {
            offerRepository.getAllOffers()
        }

    }

    fun selectOffer(offer: Offer) {
        _selectedOffer.value = offer
    }

    fun setDateTime(timeInMillis: Long) {
        _dateTime.value = timeInMillis
    }

    fun setAutoRepeat(it: Boolean) {
        _autoRepeat.value = it
    }

    fun rescheduleOffer() {
        // Logic to reschedule the offer
    }
}