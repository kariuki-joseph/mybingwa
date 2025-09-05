package com.example.bingwahybrid.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bingwahybrid.domain.enums.LoadingState
import com.example.bingwahybrid.domain.enums.OfferType
import com.example.bingwahybrid.domain.model.Offer
import com.example.bingwahybrid.domain.offers.repository.OfferRepository
import com.example.bingwahybrid.domain.sitelink.usecase.DeleteSiteLinkOfferUseCase
import com.example.bingwahybrid.domain.usecase.AddOfferUseCase
import com.example.bingwahybrid.domain.usecase.GetOfferByPriceUseCase
import com.example.bingwahybrid.domain.utils.NavigationManager
import com.example.bingwahybrid.presentation.dto.OfferDetails
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

private const val TAG = "OffersViewModel"

@HiltViewModel
class OffersViewModel @Inject constructor(
    private val getOfferByPriceUseCase: GetOfferByPriceUseCase,
    private val addOffersUseCase: AddOfferUseCase,
    private val offerRepository: OfferRepository,
    private val sharedOffersRepository: SharedOffersRepository,
    private val deleteSiteLinkOfferUseCase: DeleteSiteLinkOfferUseCase,
) : ViewModel() {
    private val _offersLoadingState = MutableStateFlow<LoadingState>(LoadingState.Idle)
    val offersLoadingState: StateFlow<LoadingState> = _offersLoadingState.asStateFlow()

    private val allOffers = offerRepository.offers
        .onStart { _offersLoadingState.value = LoadingState.Loading }
        .map { offers ->
            _offersLoadingState.value = LoadingState.Success("Loaded ${offers.size} offers")
            offers
        }
        .catch { e ->
            _offersLoadingState.value = LoadingState.Failure(e.message ?: "Unknown error")
            emit(emptyList())
        }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList()
        )

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage

    private val _addOfferSuccess = MutableStateFlow(false)
    val addOfferSuccess: StateFlow<Boolean> = _addOfferSuccess

    private val _editOfferSuccess = MutableStateFlow(false)
    val editOfferSuccess: StateFlow<Boolean> = _editOfferSuccess

    private val _selectedOffer = MutableStateFlow<Offer?>(null)

    private val _offerDetails = MutableStateFlow(OfferDetails())
    val offerDetails: StateFlow<OfferDetails> = _offerDetails

    private val _selectedOfferType = MutableStateFlow<OfferType>(OfferType.NONE)
    val selectedOfferType: StateFlow<OfferType> = _selectedOfferType

    private val _filteredOffers = MutableStateFlow<List<Offer>>(emptyList())
    val filteredOffers: StateFlow<List<Offer>> = _filteredOffers

    private val _isDeleting = MutableStateFlow(false)
    val isDeleting: StateFlow<Boolean> = _isDeleting.asStateFlow()

    private val _deleteSuccess = MutableStateFlow(false)
    val deleteSuccess: StateFlow<Boolean> = _deleteSuccess.asStateFlow()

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

    fun setOfferTypeToAdd(offerType: OfferType) {
        sharedOffersRepository.setOfferTypeToAdd(offerType)
    }

    fun getOfferTypeToAdd(): OfferType {
        return sharedOffersRepository.getOfferTypeToAdd()
    }

    fun onOfferTypeSelected(offerType: OfferType) {
        _selectedOfferType.value = offerType
    }

    suspend fun getOfferById(offerId: UUID) {
        offerRepository.getOfferById(offerId)?.let { offer ->
            _selectedOffer.value = offer
            _offerDetails.value = OfferDetails(
                offerName = offer.name,
                ussdCode = offer.ussdCode,
                price = offer.price.toString(),
                type = offer.type,
                autoReschedule = offer.autoReschedule,
                isActive = offer.isActive,
                settings = offer.settings
            )
        }
    }

    fun updateOfferDetails(newDetails: OfferDetails) {
        _offerDetails.value = newDetails
    }

    fun saveOffer() {
        val newOffer = Offer(
            id = UUID.randomUUID(),
            name = _offerDetails.value.offerName,
            ussdCode = _offerDetails.value.ussdCode,
            price = _offerDetails.value.price.toIntOrNull() ?: 0,
            type = getOfferTypeToAdd(),
            isActive = _offerDetails.value.isActive,
            settings = _offerDetails.value.settings
        )

        viewModelScope.launch {
            try {
                val existingOffer = getOfferByPriceUseCase(newOffer.price)
                if (existingOffer != null) {
                    throw Exception("An offer with similar amount exists. Please try a different amount")
                }

                addOffersUseCase(newOffer)
                _addOfferSuccess.value = true
                _snackbarMessage.value = "Offer added successfully"
            } catch (e: Exception) {
                _snackbarMessage.value = e.message
                _addOfferSuccess.value = false
            }
        }
    }

    fun updateOffer() {
        viewModelScope.launch {
            _selectedOffer.value.let { offer ->
                if (offer == null) return@launch

                val updatedOffer = offer.copy(
                    name = _offerDetails.value.offerName,
                    ussdCode = _offerDetails.value.ussdCode,
                    price = _offerDetails.value.price.toIntOrNull() ?: 0,
                    type = _offerDetails.value.type,
                    autoReschedule = _offerDetails.value.autoReschedule,
                    isActive = _offerDetails.value.isActive,
                    settings = _offerDetails.value.settings
                )

                try {
                    val existingOffer = getOfferByPriceUseCase(updatedOffer.price)
                    if (existingOffer != null && existingOffer.id != updatedOffer.id) {
                        throw Exception("An offer with similar amount exists. Please try a different amount")
                    }

                    offerRepository.updateOffer(updatedOffer)
                    _editOfferSuccess.value = true
                    _snackbarMessage.value = "Offer updated successfully"
                    NavigationManager.back()
                } catch (e: Exception) {
                    _editOfferSuccess.value = false
                    _snackbarMessage.value = e.message
                }
            }
        }
    }

    fun deleteOffer() {
        _selectedOffer.value?.let { offer ->
            viewModelScope.launch {
                try {
                    _deleteSuccess.value = false
                    _isDeleting.value = true

                    if (offer.isSiteLinked) {
                        deleteSiteLinkOfferUseCase(offer)
                    }
                    offerRepository.deleteOffer(offer)
                    _deleteSuccess.value = true
                    _snackbarMessage.value = "Offer deleted successfully"
                    NavigationManager.back()
                } catch (e: Exception) {
                    _deleteSuccess.value = false
                    _snackbarMessage.value = e.message.toString()
                } finally {
                    _isDeleting.value = false
                }
            }
        }
    }

    fun toggleOfferActive(offer: Offer, isActive: Boolean) {
        viewModelScope.launch {
            try {
                val updatedOffer = offer.copy(isActive = isActive)
                offerRepository.updateOffer(updatedOffer)
                _snackbarMessage.value = if (isActive) "Offer activated" else "Offer deactivated"
            } catch (e: Exception) {
                _snackbarMessage.value = e.message
            }
        }
    }

    fun resetSnackbarMessage() {
        _snackbarMessage.value = null
    }

    fun resetDeleteSuccess() {
        _deleteSuccess.value = false
    }
}

