package com.example.bingwahybrid.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bingwahybrid.domain.model.SubscriptionPackage
import com.example.bingwahybrid.domain.repository.PaymentRepository
import com.example.bingwahybrid.domain.usecase.subscriptions.GetSubscriptionPackagesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class SubscriptionsViewModel @Inject constructor(
    private val getSubscriptionPackagesUseCase: GetSubscriptionPackagesUseCase,
    private val paymentRepository: PaymentRepository,
) : ViewModel() {
    val plans: StateFlow<List<SubscriptionPackage>> = getSubscriptionPackagesUseCase.subscriptions

    private val _chosenPlan = MutableStateFlow<SubscriptionPackage?>(null)
    val chosenPlan: StateFlow<SubscriptionPackage?> = _chosenPlan.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage

    private val _isLoadingSubscriptionPlans = MutableStateFlow(false)
    val isLoadingSubscriptionPlans: StateFlow<Boolean> = _isLoadingSubscriptionPlans

    init {
        loadSubscriptionPlans()
    }

    private fun loadSubscriptionPlans() {
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    _isLoadingSubscriptionPlans.value = true
                    getSubscriptionPackagesUseCase()
                    _isLoadingSubscriptionPlans.value = false
                }
            } catch (e: Exception) {
                _isLoadingSubscriptionPlans.value = false
                _errorMessage.value = e.message
            }
        }
    }

    fun setChosenPlan(subscriptionPackage: SubscriptionPackage) {
        paymentRepository.setSubscription(subscriptionPackage)

        if (_chosenPlan.value == subscriptionPackage) {
            _chosenPlan.value = null
            return
        }
        _chosenPlan.value = subscriptionPackage
    }

    fun resetSnackbarMessage() {
        _errorMessage.value = null
    }
}