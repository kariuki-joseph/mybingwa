package com.example.bingwahybrid.presentation.offers.actions.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bingwahybrid.domain.enums.TransactionStatus
import com.example.bingwahybrid.domain.featureflags.FeatureFlags
import com.example.bingwahybrid.domain.offers.model.Offer
import com.example.bingwahybrid.domain.offers.model.supportsStrictMode
import com.example.bingwahybrid.domain.offers.repository.OfferRepository
import com.example.bingwahybrid.domain.offers.workflows.DuplicateOfferTransitionRuleException
import com.example.bingwahybrid.domain.offers.workflows.model.OfferTransitionRule
import com.example.bingwahybrid.domain.offers.workflows.repository.OfferTransitionRuleRepository
import com.example.bingwahybrid.presentation.offers.actions.enums.OfferActionsUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class OfferActionsViewModel @Inject constructor(
    private val offerRepository: OfferRepository,
    private val offerTransitionRuleRepository: OfferTransitionRuleRepository,
    featureFlags: FeatureFlags,
) : ViewModel() {
    private var currentOfferId: UUID? = null
    private val _currentOffer = MutableStateFlow<Offer?>(null)
    val currentOffer: StateFlow<Offer?> = _currentOffer.asStateFlow()

    private val _transitionRules: MutableStateFlow<List<OfferTransitionRule>> =
        MutableStateFlow(emptyList())
    val transitionRules: StateFlow<List<OfferTransitionRule>> = _transitionRules

    val allOffers: StateFlow<List<Offer>> = offerRepository.offers.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(500),
        emptyList()
    )
    private val _uiState = MutableStateFlow(OfferActionsUiState())
    val uiState: StateFlow<OfferActionsUiState> = _uiState

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    val isAutoTopUpEnabled: StateFlow<Boolean> = featureFlags.isAutoTopUpEnabled
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), initialValue = false)

    fun loadTransitionsForOffer(offerId: UUID) {
        currentOfferId = offerId
        viewModelScope.launch(Dispatchers.IO) {
            val currentOffer = offerRepository.getOfferById(offerId)
            _transitionRules.value = offerTransitionRuleRepository.getRulesForOffer(offerId)

            val defaultFilter = if (currentOffer?.supportsStrictMode() == true) {
                TransactionStatus.FAILED_ALREADY_RECOMMENDED
            } else {
                TransactionStatus.FAILED
            }

            withContext(Dispatchers.Main) {
                _uiState.value = _uiState.value.copy(selectedTransactionStatusFilter = defaultFilter)
                _currentOffer.value = currentOffer
            }
        }
    }

    fun setTransactionStatusFilter(status: TransactionStatus) {
        when (status) {
            TransactionStatus.FAILED_ALREADY_RECOMMENDED,
            TransactionStatus.SUCCESS,
            TransactionStatus.FAILED -> {
                _uiState.value = _uiState.value.copy(selectedTransactionStatusFilter = status)
            }

            else -> Unit
        }
    }

    fun startOfferSearch() {
        _uiState.value = _uiState.value.copy(
            isSearching = true,
            searchQuery = "",
        )
    }

    fun stopOfferSearch() {
        _uiState.value = _uiState.value.copy(
            isSearching = false,
            searchQuery = "",
        )
    }

    fun setOfferSearchQuery(query: String) {
        _uiState.value = _uiState.value.copy(searchQuery = query)
    }

    fun addTransitionRuleForNextOffer(
        nextOfferId: UUID,
        requireTopUp: Boolean,
        topUpMessage: String,
    ) {
        val sourceOfferId = currentOfferId ?: return
        val transactionStatus = _uiState.value.selectedTransactionStatusFilter
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val rule = OfferTransitionRule(
                    id = UUID.randomUUID(),
                    sourceOfferId = sourceOfferId,
                    sourceTransactionStatus = transactionStatus,
                    nextOfferId = nextOfferId,
                    priority = 0,
                    requireTopUp = requireTopUp,
                    topUpMessage = topUpMessage
                        .trim()
                        .takeIf { requireTopUp && it.isNotEmpty() },
                )
                offerTransitionRuleRepository.addRule(rule)
                val updated = offerTransitionRuleRepository.getRulesForOffer(sourceOfferId)
                withContext(Dispatchers.Main) {
                    _transitionRules.value = updated
                    _uiState.value = _uiState.value.copy(
                        isSearching = false,
                        searchQuery = "",
                    )
                }
            } catch (e: DuplicateOfferTransitionRuleException) {
                withContext(Dispatchers.Main) {
                    _snackbarMessage.value = e.message
                }
            }
        }
    }

    fun updateTransitionRuleTopUpSettings(
        ruleId: UUID,
        requireTopUp: Boolean,
        topUpMessage: String,
    ) {
        val sourceOfferId = currentOfferId ?: return
        viewModelScope.launch(Dispatchers.IO) {
            val rule = offerTransitionRuleRepository.getRuleById(ruleId) ?: return@launch
            val updatedRule = rule.copy(
                requireTopUp = requireTopUp,
                topUpMessage = topUpMessage
                    .trim()
                    .takeIf { requireTopUp && it.isNotEmpty() },
            )
            offerTransitionRuleRepository.updateRule(updatedRule)
            val updated = offerTransitionRuleRepository.getRulesForOffer(sourceOfferId)
            withContext(Dispatchers.Main) {
                _transitionRules.value = updated
                _snackbarMessage.value = "Auto-topup settings saved"
            }
        }
    }

    fun deleteTransitionRule(ruleId: UUID) {
        val sourceOfferId = currentOfferId ?: return
        viewModelScope.launch(Dispatchers.IO) {
            offerTransitionRuleRepository.deleteRule(ruleId)
            val updated = offerTransitionRuleRepository.getRulesForOffer(sourceOfferId)
            _snackbarMessage.value = "Action deleted successfully"
            withContext(Dispatchers.Main) {
                _transitionRules.value = updated
            }
        }
    }

    fun resetSnackbarMessage() {
        _snackbarMessage.value = null
    }
}
