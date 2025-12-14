package com.example.bingwahybrid.presentation.sitelink.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bingwahybrid.domain.offers.enums.OfferType
import com.example.bingwahybrid.domain.offers.model.Offer
import com.example.bingwahybrid.domain.offers.repository.OfferRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class AddSiteLinkOfferViewModel @Inject constructor(
    private val offerRepository: OfferRepository,
) : ViewModel() {
    private val _onlineOffers = MutableStateFlow<List<Offer>>(emptyList())
    private val onlineOffers: StateFlow<List<Offer>> = _onlineOffers.asStateFlow()
    private val allOffers: StateFlow<List<Offer>> = offerRepository.offers.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    private val _selectedOfferType = MutableStateFlow(OfferType.NONE)
    val selectedOfferType: StateFlow<OfferType> = _selectedOfferType.asStateFlow()

    val filteredOffers: StateFlow<List<Offer>> = combine(
        allOffers,
        onlineOffers,
        selectedOfferType
    ) { localOffers, onlineOffers, offerType ->
        val filtered = localOffers.filter { offer -> onlineOffers.none { it.id == offer.id } }
        filterOffers(filtered, offerType)
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    private val _loadingStates =
        MutableStateFlow(mutableMapOf<UUID, Boolean>())
    val loadingStates: StateFlow<Map<UUID, Boolean>> = _loadingStates

    private val _isLoadingOffers = MutableStateFlow(false)
    val isLoadingOffers: StateFlow<Boolean> = _isLoadingOffers.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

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

    suspend fun fetchOnlineOffers(isInitial: Boolean = false) {
        _isLoadingOffers.value = isInitial
        try {
            val onlineOffers = offerRepository.getRemoteOffers(channel = "sitelink")
            _onlineOffers.value = onlineOffers
        } catch (e: Exception) {
            _errorMessage.value = e.message
        } finally {
            _isLoadingOffers.value = false
        }
    }

    fun addOfferToSiteLink(offer: Offer) {
        viewModelScope.launch(Dispatchers.IO) {
            _loadingStates.value = _loadingStates.value.toMutableMap().apply {
                this[offer.id] = true
            }

            try {
                offerRepository.addOfferRemote(offer)
                offerRepository.addChannelToOffer(offer.id, "sitelink")
                fetchOnlineOffers()
            } catch (e: Exception) {
                _errorMessage.value = e.message
                Log.e("AddSiteLinkOfferVM", "Error adding offer: ${e.message}", e)
            } finally {
                _loadingStates.value = _loadingStates.value.toMutableMap().apply {
                    this[offer.id] = false
                }
            }
        }
    }

}