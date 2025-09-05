package com.example.bingwahybrid.presentation.sitelink.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bingwahybrid.domain.enums.OfferType
import com.example.bingwahybrid.domain.model.Offer
import com.example.bingwahybrid.domain.offers.repository.OfferRepository
import com.example.bingwahybrid.domain.offers.usecase.GetOffersUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class AddSiteLinkOfferViewModel @Inject constructor(
    private val getOffersUseCase: GetOffersUseCase,
    private val offerRepository: OfferRepository,
) : ViewModel() {
    private val allOffers: StateFlow<List<Offer>> = offerRepository.offers.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    private val _selectedOfferType = MutableStateFlow<OfferType>(OfferType.NONE)
    val selectedOfferType: StateFlow<OfferType> = _selectedOfferType

    private val _filteredOffers = MutableStateFlow<List<Offer>>(emptyList())
    val filteredOffers: StateFlow<List<Offer>> = _filteredOffers

    init {
        observeFilteredOffers()
    }

    private fun observeFilteredOffers() {
        combine(allOffers, selectedOfferType) { offers, offerType ->
            filterOffers(offers, offerType)
        }.onEach { filtered ->
            _filteredOffers.value = filtered
        }.launchIn(viewModelScope)
    }

    private fun filterOffers(offers: List<Offer>, offerType: OfferType): List<Offer> {
        return when (offerType) {
            OfferType.NONE -> offers
            OfferType.DATA -> offers.filter { it.type == OfferType.DATA }
            OfferType.VOICE -> offers.filter { it.type == OfferType.VOICE }
            OfferType.SMS -> offers.filter { it.type == OfferType.SMS }
        }
    }

    fun onOfferTypeSelected(offerType: OfferType) {
        _selectedOfferType.value = offerType
    }
}