package com.example.bingwahybrid.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bingwahybrid.domain.model.Subscription
import com.example.bingwahybrid.domain.repository.SubscriptionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SubscriptionsViewModel @Inject constructor(
    private val subscriptionRepository: SubscriptionRepository,
) : ViewModel() {
    private val _activePlan = MutableStateFlow<Subscription?>(null)
    val activePlan: StateFlow<Subscription?> = _activePlan.asStateFlow()

    private val _plans = MutableStateFlow<List<Subscription>>(emptyList())
    val plans: StateFlow<List<Subscription>> = _plans.asStateFlow()

    private val _chosenPlan = MutableStateFlow<Subscription?>(null)
    val chosenPlan: StateFlow<Subscription?> = _chosenPlan.asStateFlow()

    init {
        loadActiveSubscriptionPlan()
        loadSubscriptionPlans()
    }

    private fun loadActiveSubscriptionPlan() {
        viewModelScope.launch(Dispatchers.IO) {
            _activePlan.value = subscriptionRepository.getActiveSubscriptionPlan()
        }
    }

    private fun loadSubscriptionPlans() {
        viewModelScope.launch(Dispatchers.IO) {
            _plans.value = subscriptionRepository.getSubscriptionPlans()
        }
    }

    fun setChosenPlan(subscription: Subscription) {
        if(_chosenPlan.value == subscription){
            _chosenPlan.value = null
            return
        }
        _chosenPlan.value = subscription
    }
}