package com.example.bingwahybrid.presentation.offers.actions.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bingwahybrid.domain.offers.model.Offer
import com.example.bingwahybrid.domain.offers.repository.OfferRepository
import com.example.bingwahybrid.domain.offers.workflows.model.OfferTransitionRule
import com.example.bingwahybrid.domain.offers.workflows.repository.OfferTransitionRuleRepository
import com.example.bingwahybrid.presentation.offers.actions.enums.OfferActionsUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class OfferActionsViewModel @Inject constructor(
    private val offerRepository: OfferRepository,
    private val offerTransitionRuleRepository: OfferTransitionRuleRepository
) : ViewModel() {
    private var currentOfferId: UUID? = null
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

    fun loadTransitionsForOffer(offerId: UUID) {
        currentOfferId = offerId
        viewModelScope.launch(Dispatchers.IO) {
            _transitionRules.value = offerTransitionRuleRepository.getRulesForOffer(offerId)
        }
    }
}