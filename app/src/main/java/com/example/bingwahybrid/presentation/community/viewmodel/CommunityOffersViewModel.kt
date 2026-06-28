package com.example.bingwahybrid.presentation.community.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bingwahybrid.domain.enums.LoadingState
import com.example.bingwahybrid.domain.enums.SubscriptionType
import com.example.bingwahybrid.domain.features.enums.FeatureCodes
import com.example.bingwahybrid.domain.features.repository.FeatureRepository
import com.example.bingwahybrid.domain.offers.model.Offer
import com.example.bingwahybrid.domain.offers.model.OfferVerificationInfo
import com.example.bingwahybrid.domain.offers.repository.OfferRepository
import com.example.bingwahybrid.domain.offers.repository.OfferVerificationRepository
import com.example.bingwahybrid.domain.offers.usecase.CreateVerifiedOfferUseCase
import com.example.bingwahybrid.domain.subscriptions.repository.SubscriptionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

data class HakikishaOfferWithStatus(
    val offer: Offer,
    val verificationInfo: OfferVerificationInfo,
    val isLocked: Boolean,
    val requiresPurchase: Boolean
)

data class DownloadOfferDialogState(
    val offer: Offer,
    val verificationInfo: OfferVerificationInfo,
    val selectedPrice: Int,
    val existingOfferAtPrice: Offer? = null,
)

@HiltViewModel
class CommunityOffersViewModel @Inject constructor(
    private val offerRepository: OfferRepository,
    private val offerVerificationRepository: OfferVerificationRepository,
    private val createVerifiedOfferUseCase: CreateVerifiedOfferUseCase,
    private val featureRepository: FeatureRepository,
    private val subscriptionRepository: SubscriptionRepository,
) : ViewModel() {
    private val hakikishaFeatureCode = FeatureCodes.SUBSCRIPTION_HAKIKISHA_OFFERS

    private val _loadingState = MutableStateFlow<LoadingState>(LoadingState.Idle)
    val loadingState: StateFlow<LoadingState> = _loadingState.asStateFlow()

    private val _hakikishaOffers =
        MutableStateFlow<List<HakikishaOfferWithStatus>>(emptyList())
    val hakikishaOffers: StateFlow<List<HakikishaOfferWithStatus>> =
        _hakikishaOffers.asStateFlow()

    private val _downloadingOfferIds = MutableStateFlow<Set<UUID>>(emptySet())
    val downloadingOfferIds: StateFlow<Set<UUID>> = _downloadingOfferIds.asStateFlow()

    private val _snackBarMessage = MutableStateFlow<String?>(null)
    val snackBarMessage: StateFlow<String?> = _snackBarMessage

    private val _showDownloadOfferDialog = MutableStateFlow<DownloadOfferDialogState?>(null)
    val showDownloadOfferDialog: StateFlow<DownloadOfferDialogState?> =
        _showDownloadOfferDialog.asStateFlow()

    /** Remaining time in ms for UNLIMITED `subscription.hakikishaoffers`, or 0 if none / expired. */
    private val _hakikishaRemainingMs = MutableStateFlow(0L)
    val hakikishaRemainingMs: StateFlow<Long> = _hakikishaRemainingMs.asStateFlow()

    private var countdownJob: Job? = null

    init {
        loadHakikishaOffers()
        observeHakikishaSubscription()
    }

    override fun onCleared() {
        super.onCleared()
        stopCountdownTimer()
    }

    private fun observeHakikishaSubscription() {
        viewModelScope.launch {
            subscriptionRepository.activePlansFlow.collect { subscriptions ->
                val unlimitedSubscription = subscriptions.firstOrNull {
                    it.featureCode == hakikishaFeatureCode &&
                            it.type == SubscriptionType.UNLIMITED &&
                            it.limit > System.currentTimeMillis()
                }

                if (unlimitedSubscription != null) {
                    startCountdownTimer(unlimitedSubscription.limit)
                } else {
                    stopCountdownTimer()
                    _hakikishaRemainingMs.value = 0L
                }
                recomputeHakikishaOfferLocks()
            }
        }
    }

    /** Refresh lock flags when subscription state changes (e.g. user buys Hakikisha pass while on screen). */
    private suspend fun recomputeHakikishaOfferLocks() {
        val current = _hakikishaOffers.value
        if (current.isEmpty()) return
        val hasHakikishaOffersSubscription =
            subscriptionRepository.hasSubscriptionForFeature(hakikishaFeatureCode)
        _hakikishaOffers.value = current.map { status ->
            val requiresPurchase = status.requiresPurchase
            val hasSubscription = if (requiresPurchase) {
                hasHakikishaOffersSubscription ||
                        subscriptionRepository.hasSubscriptionForFeature(status.verificationInfo.code)
            } else {
                false
            }
            status.copy(isLocked = requiresPurchase && !hasSubscription)
        }
    }

    private fun startCountdownTimer(limit: Long) {
        stopCountdownTimer()
        countdownJob = viewModelScope.launch {
            while (true) {
                val remainingTime = limit - System.currentTimeMillis()
                if (remainingTime <= 0) {
                    _hakikishaRemainingMs.value = 0L
                    break
                } else {
                    _hakikishaRemainingMs.value = remainingTime
                }
                delay(1000L)
            }
        }
    }

    private fun stopCountdownTimer() {
        countdownJob?.cancel()
        countdownJob = null
    }

    fun loadHakikishaOffers() {
        viewModelScope.launch {
            try {
                _loadingState.value = LoadingState.Loading

                val features = featureRepository.fetchAllFeatures()
                featureRepository.saveFeatures(features)

                val verifiedOffers = offerRepository.getVerifiedOffers()
                val hasHakikishaOffersSubscription =
                    subscriptionRepository.hasSubscriptionForFeature(hakikishaFeatureCode)

                val offersWithStatus = buildList {
                    for ((offer, verificationInfo) in verifiedOffers) {
                        val feature = featureRepository.getFeatureByCode(verificationInfo.code)
                        val requiresPurchase = feature?.requiresPurchase ?: false

                        val hasSubscription = if (requiresPurchase) {
                            hasHakikishaOffersSubscription ||
                                    subscriptionRepository.hasSubscriptionForFeature(
                                        verificationInfo.code
                                    )
                        } else {
                            false
                        }

                        val isLocked = requiresPurchase && !hasSubscription
                        add(
                            HakikishaOfferWithStatus(
                                offer = offer,
                                verificationInfo = verificationInfo,
                                isLocked = isLocked,
                                requiresPurchase = requiresPurchase,
                            ),
                        )
                    }
                }

                _hakikishaOffers.value = offersWithStatus
                _loadingState.value = LoadingState.Success("Loaded ${offersWithStatus.size} offers")
            } catch (e: Exception) {
                _loadingState.value = LoadingState.Failure(e.message ?: "Failed to load offers")
                _snackBarMessage.value = "Failed to load offers: ${e.message}"
            }
        }
    }

    fun downloadOffer(offer: Offer, verificationInfo: OfferVerificationInfo) {
        _showDownloadOfferDialog.value = DownloadOfferDialogState(
            offer = offer,
            verificationInfo = verificationInfo,
            selectedPrice = offer.price,
        )
    }

    fun confirmDownloadOffer(price: Int) {
        val dialogState = _showDownloadOfferDialog.value ?: return
        viewModelScope.launch {
            try {
                val existingOffer = offerRepository.getOfferByPrice(price)
                if (existingOffer != null) {
                    _showDownloadOfferDialog.value = dialogState.copy(
                        selectedPrice = price,
                        existingOfferAtPrice = existingOffer,
                    )
                } else {
                    proceedWithDownload(dialogState.offer, dialogState.verificationInfo, price)
                    _showDownloadOfferDialog.value = null
                }
            } catch (e: Exception) {
                _snackBarMessage.value = "Failed to download offer: ${e.message}"
            }
        }
    }

    fun confirmReplaceAtSelectedPrice() {
        val dialogState = _showDownloadOfferDialog.value ?: return
        val existingOffer = dialogState.existingOfferAtPrice ?: return
        viewModelScope.launch {
            try {
                proceedWithOverwrite(
                    existingOffer = existingOffer,
                    downloadedOffer = dialogState.offer,
                    verificationInfo = dialogState.verificationInfo,
                    price = dialogState.selectedPrice,
                )
                _showDownloadOfferDialog.value = null
            } catch (e: Exception) {
                _snackBarMessage.value = "Failed to replace offer: ${e.message}"
            }
        }
    }

    fun editSelectedPrice() {
        val dialogState = _showDownloadOfferDialog.value ?: return
        _showDownloadOfferDialog.value = dialogState.copy(existingOfferAtPrice = null)
    }

    fun cancelDownloadOfferDialog() {
        _showDownloadOfferDialog.value = null
    }

    private suspend fun proceedWithDownload(
        offer: Offer,
        verificationInfo: OfferVerificationInfo,
        price: Int,
    ) {
        try {
            _downloadingOfferIds.value = _downloadingOfferIds.value + offer.id
            val localOfferId = UUID.randomUUID()
            val localOffer = offer.copy(
                id = localOfferId,
                price = price,
                isVerified = true,
                strictMode = offer.canEnableStrictMode(),
            )
            val localVerificationInfo = verificationInfo.copy(offerId = localOfferId)

            createVerifiedOfferUseCase(localOffer, localVerificationInfo)
            _snackBarMessage.value = "Offer '${offer.name}' downloaded successfully"
            _downloadingOfferIds.value = _downloadingOfferIds.value - offer.id
        } catch (e: Exception) {
            _snackBarMessage.value = "Failed to download offer: ${e.message}"
            _downloadingOfferIds.value = _downloadingOfferIds.value - offer.id
        }
    }

    private suspend fun proceedWithOverwrite(
        existingOffer: Offer,
        downloadedOffer: Offer,
        verificationInfo: OfferVerificationInfo,
        price: Int,
    ) {
        _downloadingOfferIds.value = _downloadingOfferIds.value + downloadedOffer.id
        try {
            val updatedOffer = existingOffer.copy(
                name = downloadedOffer.name,
                ussdCode = downloadedOffer.ussdCode,
                price = price,
                type = downloadedOffer.type,
                tag = downloadedOffer.tag,
                isVerified = true,
                isActive = downloadedOffer.isActive,
                strictMode = existingOffer.canEnableStrictMode(),
            )
            offerRepository.updateOffer(updatedOffer)
            val updatedVerificationInfo = verificationInfo.copy(offerId = existingOffer.id)
            offerVerificationRepository.save(updatedVerificationInfo)
            _snackBarMessage.value = "Offer '${downloadedOffer.name}' replaced successfully"
        } finally {
            _downloadingOfferIds.value = _downloadingOfferIds.value - downloadedOffer.id
        }
    }

    fun resetSnackBarMessage() {
        _snackBarMessage.value = null
    }
}
