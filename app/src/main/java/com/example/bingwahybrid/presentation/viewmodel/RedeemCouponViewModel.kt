package com.example.bingwahybrid.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bingwahybrid.data.remote.api.response.RedeemCouponResult
import com.example.bingwahybrid.domain.subscriptions.repository.SubscriptionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RedeemCouponViewModel @Inject constructor(
    private val subscriptionRepository: SubscriptionRepository
) : ViewModel() {
    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    private val _redeemCouponResult = MutableStateFlow<RedeemCouponResult?>(null)
    val redeemCouponResult: StateFlow<RedeemCouponResult?> = _redeemCouponResult

    fun redeemCoupon(couponCode: String, featureCode: String) {
        _loading.value = true
        _error.value = null
        viewModelScope.launch {
            try {
                val result = subscriptionRepository.redeemCoupon(couponCode, featureCode)
                _redeemCouponResult.value = result
            } catch (e: Exception) {
                _error.value = e.message
            } finally {
                _loading.value = false
            }
        }
    }
} 