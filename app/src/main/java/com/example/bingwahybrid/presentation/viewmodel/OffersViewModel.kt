package com.example.bingwahybrid.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bingwahybrid.data.enums.OfferType
import com.example.bingwahybrid.data.model.Offer
import com.example.bingwahybrid.presentation.dto.OfferDetails
import com.example.bingwahybrid.data.local.entity.OfferEntity
import com.example.bingwahybrid.data.repository.OfferRepository
import com.example.bingwahybrid.domain.utils.NavigationManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class OffersViewModel @Inject constructor(
    private val offerRepository: OfferRepository,
) : ViewModel() {

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage

    val offers: StateFlow<List<Offer>> = offerRepository.offers

    private val _selectedOffer = MutableStateFlow<Offer?>(null)

    private val _offerDetails = MutableStateFlow(OfferDetails())
    val offerDetails: StateFlow<OfferDetails> = _offerDetails

    init {
        getAllOffers()
        viewModelScope.launch {
            if (offers.value.size < 3) {
                createDefaultOffers()
            }
        }
    }

    private fun getAllOffers() {
        viewModelScope.launch {
            offerRepository.getAllOffers()
        }
    }

    private suspend fun createDefaultOffers() {
        val defaultOffers = listOf(
            OfferEntity(
                id = UUID.randomUUID(),
                name = "5 GB for 3 Hrs",
                ussdCode = "*180*5*2*BH*1*1#",
                price = 50,
                type = OfferType.VOICE
            ),
            OfferEntity(
                id = UUID.randomUUID(),
                name = "350 MB Valid 7 Days",
                ussdCode = "*180*5*2*BH*3*1#",
                price = 49,
                type = OfferType.DATA
            ),
            OfferEntity(
                id = UUID.randomUUID(),
                name = "6 GB Valid 7 Days",
                ussdCode = "*180*5*2*BH*4*1#",
                price = 300,
                type = OfferType.SMS
            ),
            OfferEntity(
                id = UUID.randomUUID(),
                name = "1 GB Valid 1 Hour",
                ussdCode = "*180*5*2*BH*5*1#",
                price = 19,
                type = OfferType.SMS
            ),

        )
        defaultOffers.forEach { offer ->
            offerRepository.insertOffer(offer)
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
            _snackbarMessage.value = "Offer added successfully"
            clearOfferFields()
        }
    }

    fun updateOffer() {
        viewModelScope.launch {
            _selectedOffer.value.let {
                if (it == null) return@launch
                it.updateOffer(
                    name = _offerDetails.value.offerName,
                    ussdCode = _offerDetails.value.ussdCode,
                    price = _offerDetails.value.price.toIntOrNull() ?: 0,
                    type = it.type
                )

                viewModelScope.launch {
                    offerRepository.updateOffer(it)
                    _snackbarMessage.value = "Offer updated successfully"
                    NavigationManager.back()
                }
                clearOfferFields()
            }
        }
    }

    private fun clearOfferFields() {
        _offerDetails.value = OfferDetails()
    }

    fun deleteOffer() {
        _selectedOffer.value?.let {
            viewModelScope.launch {
                offerRepository.deleteOffer(it)
                _snackbarMessage.value = "Offer deleted successfully"
                NavigationManager.back()
            }
        }
    }

    fun resetSnackbarMessage() {
        _snackbarMessage.value = null
    }
}