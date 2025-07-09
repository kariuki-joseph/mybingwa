package com.example.bingwahybrid.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bingwahybrid.data.remote.api.response.RedeemCouponResult
import com.example.bingwahybrid.domain.repository.SubscriptionPlanRepository
import com.example.bingwahybrid.domain.enums.SubscriptionType
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RedeemCouponViewModel @Inject constructor(
    private val subscriptionPlanRepository: SubscriptionPlanRepository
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
                val result = subscriptionPlanRepository.redeemCoupon(couponCode, featureCode)
                _redeemCouponResult.value = result
                _loading.value = false
                // If successful, add durationHours to the unlimited subscription(s)
                val hours = result.durationHours
                if (hours > 0) {
                    val incrementMillis = (hours * 60 * 60 * 1000).toLong()
                    subscriptionPlanRepository.incrementSubscriptionLimit(SubscriptionType.UNLIMITED, incrementMillis)
                }
            } catch (e: Exception) {
                _error.value = e.message
            } finally {
                _loading.value = false
            }
        }
    }
} 