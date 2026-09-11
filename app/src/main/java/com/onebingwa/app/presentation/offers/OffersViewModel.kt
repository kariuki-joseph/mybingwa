package com.onebingwa.app.presentation.offers

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.onebingwa.app.offers.domain.model.Offer
import com.onebingwa.app.offers.domain.model.OfferVerificationInfo
import com.onebingwa.app.offers.domain.port.inbound.OffersPort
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

data class DownloadPrompt(
    val item: SignatureOfferItem,
    val amountText: String,
    val existingOffer: Offer? = null,
)

data class DryRunPrompt(
    val item: SignatureOfferItem,
    val phoneText: String = "",
)

data class DryRunResultUi(
    val success: Boolean,
    val title: String,
    val body: String,
)

@HiltViewModel
class OffersViewModel @Inject constructor(
    private val offersPort: OffersPort,
) : ViewModel() {

    val myOffers: StateFlow<List<Offer>> = offersPort.myOffers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _signatureOffers = MutableStateFlow<List<SignatureOfferItem>>(emptyList())
    val signatureOffers: StateFlow<List<SignatureOfferItem>> = _signatureOffers.asStateFlow()

    private val _isLoadingSignature = MutableStateFlow(false)
    val isLoadingSignature: StateFlow<Boolean> = _isLoadingSignature.asStateFlow()

    private val _downloadingIds = MutableStateFlow<Set<String>>(emptySet())
    val downloadingIds: StateFlow<Set<String>> = _downloadingIds.asStateFlow()

    private val _dryRunningIds = MutableStateFlow<Set<String>>(emptySet())
    val dryRunningIds: StateFlow<Set<String>> = _dryRunningIds.asStateFlow()

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    private val _editingOffer = MutableStateFlow<Offer?>(null)
    val editingOffer: StateFlow<Offer?> = _editingOffer.asStateFlow()

    private val _isSavingEdit = MutableStateFlow(false)
    val isSavingEdit: StateFlow<Boolean> = _isSavingEdit.asStateFlow()

    private val _downloadPrompt = MutableStateFlow<DownloadPrompt?>(null)
    val downloadPrompt: StateFlow<DownloadPrompt?> = _downloadPrompt.asStateFlow()

    private val _dryRunPrompt = MutableStateFlow<DryRunPrompt?>(null)
    val dryRunPrompt: StateFlow<DryRunPrompt?> = _dryRunPrompt.asStateFlow()

    private val _dryRunResult = MutableStateFlow<DryRunResultUi?>(null)
    val dryRunResult: StateFlow<DryRunResultUi?> = _dryRunResult.asStateFlow()

    private val _offerPendingDelete = MutableStateFlow<Offer?>(null)
    val offerPendingDelete: StateFlow<Offer?> = _offerPendingDelete.asStateFlow()

    private val _isDeleting = MutableStateFlow(false)
    val isDeleting: StateFlow<Boolean> = _isDeleting.asStateFlow()

    init {
        viewModelScope.launch {
            myOffers.collect { refreshDownloadedFlags() }
        }
    }

    fun loadSignatureOffers() {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                _isLoadingSignature.value = true
                val remote = offersPort.getSignatureOffers()
                val localCodes = localVerificationCodes()
                _signatureOffers.value = remote.map { (offer, verification) ->
                    SignatureOfferItem(
                        remoteId = offer.id.toString(),
                        offer = offer,
                        verification = verification,
                        isDownloaded = localCodes.contains(verification.code.lowercase()),
                    )
                }
            } catch (e: Exception) {
                _message.value = e.message ?: "Failed to load Signature Offers"
            } finally {
                _isLoadingSignature.value = false
            }
        }
    }

    fun requestDownload(item: SignatureOfferItem) {
        _downloadPrompt.value = DownloadPrompt(
            item = item,
            amountText = item.offer.price.toString(),
        )
    }

    fun updateDownloadAmount(amountText: String) {
        val current = _downloadPrompt.value ?: return
        _downloadPrompt.value = current.copy(
            amountText = amountText.filter { it.isDigit() },
            existingOffer = null,
        )
    }

    fun dismissDownloadPrompt() {
        _downloadPrompt.value = null
    }

    fun confirmDownloadAmount() {
        val prompt = _downloadPrompt.value ?: return
        val amount = prompt.amountText.trim().toIntOrNull()
        if (amount == null || amount < 0) {
            _message.value = "Enter a valid selling price"
            return
        }

        viewModelScope.launch(Dispatchers.IO) {
            val existing = offersPort.findExistingByCodeAndAmount(
                prompt.item.verification.code,
                amount,
            )
            if (existing != null) {
                _downloadPrompt.value = prompt.copy(existingOffer = existing)
                return@launch
            }
            performDownload(prompt.item, amount, overwriteOffer = null)
        }
    }

    fun confirmDownloadOverwrite() {
        val prompt = _downloadPrompt.value ?: return
        val amount = prompt.amountText.trim().toIntOrNull() ?: return
        val existing = prompt.existingOffer ?: return
        performDownload(prompt.item, amount, overwriteOffer = existing)
    }

    fun requestDryRun(item: SignatureOfferItem) {
        _dryRunPrompt.value = DryRunPrompt(item = item)
    }

    fun updateDryRunPhone(phoneText: String) {
        val current = _dryRunPrompt.value ?: return
        _dryRunPrompt.value = current.copy(phoneText = phoneText.filter { it.isDigit() || it == '+' })
    }

    fun dismissDryRunPrompt() {
        _dryRunPrompt.value = null
    }

    fun confirmDryRun() {
        val prompt = _dryRunPrompt.value ?: return
        val phone = prompt.phoneText.trim()
        if (phone.isBlank()) {
            _message.value = "Enter a phone number"
            return
        }
        _dryRunPrompt.value = null
        viewModelScope.launch(Dispatchers.IO) {
            try {
                _dryRunningIds.value = _dryRunningIds.value + prompt.item.remoteId
                val result = offersPort.dryRun(
                    templateOffer = prompt.item.offer,
                    verification = prompt.item.verification,
                    phoneNumber = phone,
                )
                _dryRunResult.value = DryRunResultUi(
                    success = result.success,
                    title = if (result.success) "Dry run passed" else "Dry run failed",
                    body = result.message,
                )
                loadSignatureOffers()
            } catch (e: Exception) {
                _dryRunResult.value = DryRunResultUi(
                    success = false,
                    title = "Dry run failed",
                    body = e.message ?: "Dry run failed",
                )
            } finally {
                _dryRunningIds.value = _dryRunningIds.value - prompt.item.remoteId
            }
        }
    }

    fun dismissDryRunResult() {
        _dryRunResult.value = null
    }

    fun requestDelete(offer: Offer) {
        _offerPendingDelete.value = offer
    }

    fun dismissDeletePrompt() {
        _offerPendingDelete.value = null
    }

    fun confirmDelete() {
        val offer = _offerPendingDelete.value ?: return
        viewModelScope.launch(Dispatchers.IO) {
            try {
                _isDeleting.value = true
                offersPort.deleteOffer(offer)
                _offerPendingDelete.value = null
                _message.value = "Offer deleted"
                loadSignatureOffers()
            } catch (e: Exception) {
                _message.value = e.message ?: "Failed to delete offer"
            } finally {
                _isDeleting.value = false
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
                offersPort.updateOffer(current.copy(name = name.trim(), price = price))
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

    private fun performDownload(
        item: SignatureOfferItem,
        amount: Int,
        overwriteOffer: Offer?,
    ) {
        _downloadPrompt.value = null
        viewModelScope.launch(Dispatchers.IO) {
            try {
                _downloadingIds.value = _downloadingIds.value + item.remoteId
                if (overwriteOffer != null) {
                    val updated = overwriteOffer.copy(
                        name = item.offer.name,
                        ussdCode = item.offer.ussdCode,
                        type = item.offer.type,
                        price = amount,
                        isVerified = true,
                        isDirty = true,
                    )
                    offersPort.replaceVerified(
                        updated,
                        item.verification.copy(offerId = overwriteOffer.id),
                    )
                    _message.value = "Offer replaced at Ksh $amount"
                } else {
                    val localId = UUID.randomUUID()
                    val localOffer = item.offer.copy(
                        id = localId,
                        price = amount,
                        isVerified = true,
                        isDirty = true,
                    )
                    offersPort.createVerified(
                        localOffer,
                        item.verification.copy(offerId = localId),
                    )
                    _message.value = "Saved to My Offers at Ksh $amount"
                }
                loadSignatureOffers()
            } catch (e: Exception) {
                _message.value = e.message ?: "Failed to download offer"
            } finally {
                _downloadingIds.value = _downloadingIds.value - item.remoteId
            }
        }
    }

    private suspend fun localVerificationCodes(): Set<String> {
        return myOffers.value
            .filter { it.isVerified }
            .mapNotNull { offer ->
                offersPort.findVerificationByOfferId(offer.id, offer.namespace)?.code?.lowercase()
            }
            .toSet()
    }

    private fun refreshDownloadedFlags() {
        viewModelScope.launch(Dispatchers.IO) {
            val localCodes = localVerificationCodes()
            _signatureOffers.value = _signatureOffers.value.map { item ->
                item.copy(isDownloaded = localCodes.contains(item.verification.code.lowercase()))
            }
        }
    }
}
