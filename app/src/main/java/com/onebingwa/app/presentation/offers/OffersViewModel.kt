package com.onebingwa.app.presentation.offers

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.onebingwa.app.domain.offers.model.Offer
import com.onebingwa.app.domain.offers.model.OfferVerificationInfo
import com.onebingwa.app.domain.offers.repository.OfferRepository
import com.onebingwa.app.domain.offers.usecase.CreateVerifiedOfferUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

data class SignatureOfferItem(
    val remoteId: String,
    val offer: Offer,
    val verification: OfferVerificationInfo,
    val isDownloaded: Boolean,
)

@HiltViewModel
class OffersViewModel @Inject constructor(
    private val offerRepository: OfferRepository,
    private val createVerifiedOfferUseCase: CreateVerifiedOfferUseCase,
) : ViewModel() {

    val myOffers: StateFlow<List<Offer>> = offerRepository.offers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _signatureOffers = MutableStateFlow<List<SignatureOfferItem>>(emptyList())
    val signatureOffers: StateFlow<List<SignatureOfferItem>> = _signatureOffers.asStateFlow()

    private val _isLoadingSignature = MutableStateFlow(false)
    val isLoadingSignature: StateFlow<Boolean> = _isLoadingSignature.asStateFlow()

    private val _downloadingIds = MutableStateFlow<Set<String>>(emptySet())
    val downloadingIds: StateFlow<Set<String>> = _downloadingIds.asStateFlow()

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    private val _editingOffer = MutableStateFlow<Offer?>(null)
    val editingOffer: StateFlow<Offer?> = _editingOffer.asStateFlow()

    private val _isSavingEdit = MutableStateFlow(false)
    val isSavingEdit: StateFlow<Boolean> = _isSavingEdit.asStateFlow()

    init {
        viewModelScope.launch {
            myOffers.collect { refreshDownloadedFlags() }
        }
    }

    fun loadSignatureOffers() {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                _isLoadingSignature.value = true
                val remote = offerRepository.getVerifiedOffers()
                val localCodes = myOffers.value
                    .filter { it.isVerified }
                    .map { it.ussdCode to it.price }
                    .toSet()
                _signatureOffers.value = remote.map { (offer, verification) ->
                    SignatureOfferItem(
                        remoteId = offer.id.toString(),
                        offer = offer,
                        verification = verification,
                        isDownloaded = localCodes.contains(offer.ussdCode to offer.price),
                    )
                }
            } catch (e: Exception) {
                _message.value = e.message ?: "Failed to load Signature Offers"
            } finally {
                _isLoadingSignature.value = false
            }
        }
    }

    fun downloadOffer(item: SignatureOfferItem) {
        if (item.isDownloaded) return
        viewModelScope.launch(Dispatchers.IO) {
            try {
                _downloadingIds.value = _downloadingIds.value + item.remoteId
                val localId = UUID.randomUUID()
                val localOffer = item.offer.copy(id = localId, isVerified = true, isDirty = true)
                val localVerification = item.verification.copy(offerId = localId)
                createVerifiedOfferUseCase(localOffer, localVerification)
                _message.value = "Saved to My Offers"
                loadSignatureOffers()
            } catch (e: Exception) {
                _message.value = e.message ?: "Failed to download offer"
            } finally {
                _downloadingIds.value = _downloadingIds.value - item.remoteId
            }
        }
    }

    fun startEdit(offer: Offer) {
        _editingOffer.value = offer
    }

    fun dismissEdit() {
        _editingOffer.value = null
    }

    fun saveEdit(name: String, priceText: String) {
        val current = _editingOffer.value ?: return
        val price = priceText.trim().toIntOrNull()
        if (name.isBlank()) {
            _message.value = "Name is required"
            return
        }
        if (price == null || price < 0) {
            _message.value = "Enter a valid price"
            return
        }
        viewModelScope.launch(Dispatchers.IO) {
            try {
                _isSavingEdit.value = true
                offerRepository.updateOffer(current.copy(name = name.trim(), price = price))
                _editingOffer.value = null
                _message.value = "Offer updated"
            } catch (e: Exception) {
                _message.value = e.message ?: "Failed to update offer"
            } finally {
                _isSavingEdit.value = false
            }
        }
    }

    fun clearMessage() {
        _message.value = null
    }

    private fun refreshDownloadedFlags() {
        val localCodes = myOffers.value
            .filter { it.isVerified }
            .map { it.ussdCode to it.price }
            .toSet()
        _signatureOffers.value = _signatureOffers.value.map { item ->
            item.copy(isDownloaded = localCodes.contains(item.offer.ussdCode to item.offer.price))
        }
    }
}
