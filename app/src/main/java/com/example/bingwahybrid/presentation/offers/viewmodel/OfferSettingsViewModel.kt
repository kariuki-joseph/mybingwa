package com.example.bingwahybrid.presentation.offers.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bingwahybrid.domain.enums.AppSetting
import com.example.bingwahybrid.domain.featureflags.FeatureFlags
import com.example.bingwahybrid.domain.offers.model.Offer
import com.example.bingwahybrid.domain.offers.model.isBingwaOffer
import com.example.bingwahybrid.domain.offers.repository.OfferRepository
import com.example.bingwahybrid.domain.settings.repository.SettingsRepository
import com.example.bingwahybrid.presentation.offers.dto.OfferSettingsState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class OfferSettingsViewModel @Inject constructor(
    private val offerRepository: OfferRepository,
    private val settingsRepository: SettingsRepository,
    private val featureFlags: FeatureFlags,
) : ViewModel() {
    private val _uiState = MutableStateFlow(OfferSettingsState())
    val uiState: StateFlow<OfferSettingsState> = _uiState.asStateFlow()

    private val _currentOffer = MutableStateFlow<Offer?>(null)
    val currentOffer: StateFlow<Offer?> = _currentOffer.asStateFlow()

    val showOfferActions: StateFlow<Boolean> = featureFlags.isOfferActionsEnabled
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), initialValue = false)

    val isCustomStrictModeEnabled: StateFlow<Boolean> = featureFlags.isCustomStrictModeEnabled
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), initialValue = false)

    fun loadOffer(offerId: UUID) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            try {
                val offer = offerRepository.getOfferById(offerId)
                if (offer == null) {
                    _uiState.update { it.copy(errorMessage = "Offer not found") }
                    return@launch
                }

                _currentOffer.value = offer
                updateStatesFromDatabase(offer)

                if (offer.strictMode) {
                    ensureAllowedToProcessMessagesFromDialingSim()
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(errorMessage = e.message) }
            } finally {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    fun clearErrorMessage() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    fun updateAutoReschedule(enabled: Boolean) {
        applySettingsChange { it.copy(autoReschedule = enabled) }
    }

    fun updateUssdTimeout(seconds: Int) {
        applySettingsChange { it.copy(ussdTimeoutSeconds = seconds) }
    }

    fun updateAutoRetry(enabled: Boolean) {
        if (enabled) {
            enableAutoRetry()
        } else {
            disableAutoRetry()
        }
    }

    fun updateNumberOfRetries(count: Int) {
        if (count < 1) {
            disableAutoRetry()
            return
        }
        applySettingsChange { it.copy(numberOfRetries = count) }
    }

    fun updateRetryInterval(mins: Int) {
        applySettingsChange { it.copy(retryIntervalMins = mins) }
    }

    fun updateAutoRetryConnectionProblems(enabled: Boolean) {
        applySettingsChange { state ->
            val withAutoRetry = if (enabled && !state.autoRetry) {
                state.copy(
                    autoRetry = true,
                    numberOfRetries = state.numberOfRetries.coerceAtLeast(1),
                )
            } else {
                state
            }
            withAutoRetry.copy(autoRetryConnectionProblems = enabled)
        }
    }

    fun updateRescheduleTime(timeString: String) {
        applySettingsChange { it.copy(autoRescheduleRunTime = timeString) }
    }

    fun updateStrictMode(enabled: Boolean) {
        val offer = _currentOffer.value ?: return
        viewModelScope.launch {
            if (enabled && !canEnableStrictMode(offer)) {
                return@launch
            }
            applySettingsChange { it.copy(strictMode = enabled) }
            if (enabled) {
                ensureAllowedToProcessMessagesFromDialingSim()
            }
        }
    }

    fun reloadOffer() {
        _currentOffer.value?.id?.let { loadOffer(it) }
    }

    fun deactivateStrictModeForAllOffers() {
        viewModelScope.launch(Dispatchers.IO) {
            offerRepository.getAllOffers()
                .filter { it.strictMode }
                .forEach { offer ->
                    offerRepository.updateOffer(offer.copy(strictMode = false))
                }
        }
    }

    private fun updateStatesFromDatabase(offer: Offer) {
        _uiState.update {
            it.copy(
                autoReschedule = offer.autoReschedule,
                autoRescheduleRunTime = offer.autoRescheduleRunTime,
                ussdTimeoutSeconds = (offer.ussdTimeoutMillis / 1000).toInt(),
                autoRetry = offer.autoRetry,
                numberOfRetries = if (offer.autoRetry) {
                    offer.numberOfRetries.coerceAtLeast(1)
                } else {
                    offer.numberOfRetries
                },
                retryIntervalMins = offer.retryIntervalMins,
                autoRetryConnectionProblems = offer.autoRetryConnectionProblems,
                strictMode = offer.strictMode,
            )
        }
    }

    private fun applySettingsChange(mutator: (OfferSettingsState) -> OfferSettingsState) {
        _uiState.update(mutator)
        updateOfferToDatabase()
    }

    private fun enableAutoRetry() {
        applySettingsChange { state ->
            state.copy(
                autoRetry = true,
                numberOfRetries = state.numberOfRetries.coerceAtLeast(1),
            )
        }
    }

    private fun disableAutoRetry() {
        applySettingsChange { state ->
            state.copy(
                autoRetry = false,
                autoRetryConnectionProblems = false,
            )
        }
    }

    private fun updateOfferToDatabase() {
        viewModelScope.launch {
            try {
                _uiState.update { it.copy(isLoading = true) }

                val offer = _currentOffer.value ?: throw Exception("No offer loaded")
                val customStrictModeEnabled = isCustomStrictModeEnabled.first()
                val strictMode = if (customStrictModeEnabled) {
                    offer.strictModeIfAllowed(_uiState.value.strictMode)
                } else {
                    _uiState.value.strictMode && offer.isBingwaOffer()
                }
                val updatedOffer = offer.copy(
                    autoReschedule = _uiState.value.autoReschedule,
                    autoRescheduleRunTime = _uiState.value.autoRescheduleRunTime,
                    ussdTimeoutMillis = _uiState.value.ussdTimeoutSeconds * 1000L,
                    autoRetry = _uiState.value.autoRetry,
                    numberOfRetries = _uiState.value.numberOfRetries,
                    retryIntervalMins = _uiState.value.retryIntervalMins,
                    autoRetryConnectionProblems = _uiState.value.autoRetryConnectionProblems,
                    strictMode = strictMode,
                )

                offerRepository.updateOffer(updatedOffer)
                _currentOffer.value = updatedOffer
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(errorMessage = e.message)
                }
            } finally {
                _uiState.update {
                    it.copy(isLoading = false)
                }
            }
        }
    }

    private fun ensureAllowedToProcessMessagesFromDialingSim() {
        viewModelScope.launch(Dispatchers.IO) {
            val dialViaSim1 = settingsRepository.getSetting(AppSetting.DIAL_USSD_VIA_SIM_1)
            val processSim1Messages =
                settingsRepository.getSetting(AppSetting.RECEIVE_PAYMENTS_VIA_SIM_1)
            val processSim2Messages =
                settingsRepository.getSetting(AppSetting.RECEIVE_PAYMENTS_VIA_SIM_2)

            val dialingSimSlot = if (dialViaSim1.toBoolean()) 0 else 1
            val enabledSimSlots = mutableSetOf<Int>()

            if (processSim1Messages.toBoolean()) {
                enabledSimSlots.add(0)
            }

            if (processSim2Messages.toBoolean()) {
                enabledSimSlots.add(1)
            }

            if (!enabledSimSlots.contains(dialingSimSlot)) {
                when (dialingSimSlot) {
                    0 -> settingsRepository.saveSetting(
                        AppSetting.RECEIVE_PAYMENTS_VIA_SIM_1,
                        true.toString()
                    )

                    1 -> settingsRepository.saveSetting(
                        AppSetting.RECEIVE_PAYMENTS_VIA_SIM_2,
                        true.toString()
                    )

                    else -> {}
                }
            }
        }
    }

    private suspend fun canEnableStrictMode(offer: Offer): Boolean {
        return if (isCustomStrictModeEnabled.first()) {
            offer.canEnableStrictMode()
        } else {
            offer.isBingwaOffer()
        }
    }
}
