package com.example.bingwahybrid.presentation.sitelink.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bingwahybrid.domain.offers.enums.OfferType
import com.example.bingwahybrid.domain.offers.model.Offer
import com.example.bingwahybrid.domain.offers.repository.OfferRepository
import com.example.bingwahybrid.domain.offers.usecase.GetOffersUseCase
import com.example.bingwahybrid.domain.offers.usecase.AddSiteLinkOfferUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class AddSiteLinkOfferViewModel @Inject constructor(
    private val getOffersUseCase: GetOffersUseCase,
    private val offerRepository: OfferRepository,
    private val addSiteLinkOfferUseCase: AddSiteLinkOfferUseCase,
) : ViewModel() {

    private val onlineOffers: StateFlow<List<Offer>> = getOffersUseCase.offers

    private val allOffers: StateFlow<List<Offer>> = offerRepository.offers.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    private val _selectedOfferType = MutableStateFlow<OfferType>(OfferType.NONE)
    val selectedOfferType: StateFlow<OfferType> = _selectedOfferType

    private val _filteredOffers = MutableStateFlow<List<Offer>>(emptyList())
    val filteredOffers: StateFlow<List<Offer>> = _filteredOffers

    private val _loadingStates =
        MutableStateFlow(mutableMapOf<UUID, Boolean>())
    val loadingStates: StateFlow<Map<UUID, Boolean>> = _loadingStates

    private val _successMessage = MutableStateFlow<String?>(null)
    val successMessage: StateFlow<String?> = _successMessage.asStateFlow()

    private val _isSiteLinkLoading = MutableStateFlow(false)
    val isSiteLinkLoading: StateFlow<Boolean> = _isSiteLinkLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    init {
        observeFilteredOffers()
    }

    private fun observeFilteredOffers() {
        combine(allOffers, selectedOfferType, onlineOffers) { offers, offerType, online ->
            val filtered = offers
                .filter { offer -> online.none { it.id == offer.id } }
            filterOffers(filtered, offerType)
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

    suspend fun loadOnlineOffers(): Boolean {
        return try {
            getOffersUseCase(remote = true)
            true
        } catch (e: Exception) {
            _errorMessage.value = e.message
            false
        }
    }

    fun addOfferToSiteLink(offer: Offer) {
        viewModelScope.launch {
            _loadingStates.value = _loadingStates.value.toMutableMap().apply {
                this[offer.id] = true
            }

            try {
                withContext(Dispatchers.IO) {
                    addSiteLinkOfferUseCase(offer)
                    getOffersUseCase(remote = true)
                }
                _successMessage.value = "Offer added successfully"
            } catch (e: Exception) {
                _errorMessage.value = e.message
            } finally {
                _loadingStates.value = _loadingStates.value.toMutableMap().apply {
                    this[offer.id] = false
                }
            }
        }
    }
}