package com.example.bingwahybrid.presentation.offers.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bingwahybrid.domain.featureflags.FeatureFlags
import com.example.bingwahybrid.domain.offers.repository.OfferRepository
import dagger.hilt.android.lifecycle.HiltViewModel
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

data class OfferCompletionMessageState(
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val saveSuccess: Boolean = false,
    val errorMessage: String? = null,
    val completionMessage: String = "",
)

@HiltViewModel
class OfferCompletionMessageViewModel @Inject constructor(
    private val offerRepository: OfferRepository,
    private val featureFlags: FeatureFlags,
) : ViewModel() {
    private var currentOfferId: UUID? = null

    private val _uiState = MutableStateFlow(OfferCompletionMessageState())
    val uiState: StateFlow<OfferCompletionMessageState> = _uiState.asStateFlow()

    val isCustomStrictModeEnabled: StateFlow<Boolean> = featureFlags.isCustomStrictModeEnabled
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), initialValue = false)

    fun loadOffer(offerId: UUID) {
        currentOfferId = offerId

        viewModelScope.launch {
            if (!isCustomStrictModeEnabled.first()) return@launch

            _uiState.update { it.copy(isLoading = true) }
            try {
                val offer = offerRepository.getOfferById(offerId)
                    ?: throw IllegalStateException("Offer not found")

                _uiState.update {
                    it.copy(completionMessage = offer.completionMessage.orEmpty())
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

    fun resetSaveSuccess() {
        _uiState.update { it.copy(saveSuccess = false) }
    }

    fun saveCompletionMessage(message: String) {
        val offerId = currentOfferId ?: return

        viewModelScope.launch {
            if (!isCustomStrictModeEnabled.first()) return@launch

            _uiState.update { it.copy(isSaving = true) }
            try {
                val offer = offerRepository.getOfferById(offerId)
                    ?: throw IllegalStateException("Offer not found")
                val trimmed = message.trim()
                val normalizedMessage = trimmed.takeIf { it.isNotBlank() }
                val offerWithMessage = offer.copy(completionMessage = normalizedMessage)
                val updatedOffer = offerWithMessage.copy(
                    strictMode = offerWithMessage.strictModeIfAllowed(offer.strictMode),
                )

                offerRepository.updateOffer(updatedOffer)

                _uiState.update { it.copy(saveSuccess = true) }
            } catch (e: Exception) {
                _uiState.update { it.copy(errorMessage = e.message) }
            } finally {
                _uiState.update { it.copy(isSaving = false) }
            }
        }
    }
}
