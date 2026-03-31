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
import com.example.bingwahybrid.domain.offers.usecase.CreateVerifiedOfferUseCase
import com.example.bingwahybrid.domain.offers.usecase.DeleteOfferUseCase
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

@HiltViewModel
class CommunityOffersViewModel @Inject constructor(
    private val offerRepository: OfferRepository,
    private val createVerifiedOfferUseCase: CreateVerifiedOfferUseCase,
    private val deleteOfferUseCase: DeleteOfferUseCase,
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

    private val _showOverwriteDialog = MutableStateFlow<Pair<Offer, OfferVerificationInfo>?>(null)
    val showOverwriteDialog: StateFlow<Pair<Offer, OfferVerificationInfo>?> =
        _showOverwriteDialog.asStateFlow()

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
        viewModelScope.launch {
            try {
                val existingOffer = offerRepository.getOfferByPrice(offer.price)
                if (existingOffer != null) {
                    _showOverwriteDialog.value = Pair(offer, verificationInfo)
                    return@launch
                }
                proceedWithDownload(offer, verificationInfo)
            } catch (e: Exception) {
                _snackBarMessage.value = "Failed to download offer: ${e.message}"
            }
        }
    }

    fun confirmOverwrite() {
        val (newOffer, verificationInfo) = _showOverwriteDialog.value ?: return
        viewModelScope.launch {
            try {
                val existingOffer = offerRepository.getOfferByPrice(newOffer.price)
                existingOffer?.let { deleteOfferUseCase(it) }
                proceedWithDownload(newOffer, verificationInfo)
            } catch (e: Exception) {
                _snackBarMessage.value = "Failed to overwrite offer: ${e.message}"
            } finally {
                _showOverwriteDialog.value = null
            }
        }
    }

    fun cancelOverwrite() {
        _showOverwriteDialog.value = null
    }

    private suspend fun proceedWithDownload(offer: Offer, verificationInfo: OfferVerificationInfo) {
        try {
            _downloadingOfferIds.value = _downloadingOfferIds.value + offer.id
            createVerifiedOfferUseCase(offer, verificationInfo)
            _snackBarMessage.value = "Offer '${offer.name}' downloaded successfully"
            _downloadingOfferIds.value = _downloadingOfferIds.value - offer.id
        } catch (e: Exception) {
            _snackBarMessage.value = "Failed to download offer: ${e.message}"
            _downloadingOfferIds.value = _downloadingOfferIds.value - offer.id
        }
    }

    fun resetSnackBarMessage() {
        _snackBarMessage.value = null
    }
}
