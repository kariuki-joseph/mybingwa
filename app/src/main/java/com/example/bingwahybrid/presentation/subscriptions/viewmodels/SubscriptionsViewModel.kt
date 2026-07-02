package com.example.bingwahybrid.presentation.subscriptions.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bingwahybrid.domain.enums.LoadingState
import com.example.bingwahybrid.domain.enums.SubscriptionType
import com.example.bingwahybrid.domain.features.model.Feature
import com.example.bingwahybrid.domain.features.model.FeaturePass
import com.example.bingwahybrid.domain.features.repository.FeaturePassRepository
import com.example.bingwahybrid.domain.features.repository.FeatureRepository
import com.example.bingwahybrid.domain.subscriptions.repository.PaymentRepository
import com.example.bingwahybrid.domain.subscriptions.model.Subscription
import com.example.bingwahybrid.domain.subscriptions.model.isExpired
import com.example.bingwahybrid.domain.subscriptions.repository.SubscriptionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.net.UnknownHostException
import javax.inject.Inject

@HiltViewModel
class SubscriptionsViewModel @Inject constructor(
    private val featureRepository: FeatureRepository,
    private val featurePassRepository: FeaturePassRepository,
    private val subscriptionRepository: SubscriptionRepository,
    private val paymentRepository: PaymentRepository,
) : ViewModel() {
    private val _currentFeatureCode = MutableStateFlow<String?>(null)
    private val _currentFeature = MutableStateFlow<Feature?>(null)
    val currentFeatureCode: StateFlow<Feature?> = _currentFeature.asStateFlow()

    private val _unlimitedLimit = MutableStateFlow(0L)
    val unlimitedLimit: StateFlow<Long> = _unlimitedLimit.asStateFlow()

    private val _limitedLimit = MutableStateFlow(0L)
    val limitedLimit: StateFlow<Long> = _limitedLimit.asStateFlow()

    private val _availablePasses = MutableStateFlow<List<FeaturePass>>(emptyList())
    val availablePasses: StateFlow<List<FeaturePass>> = _availablePasses.asStateFlow()

    private val _selectedFeaturePass = MutableStateFlow(paymentRepository.getSelectedFeaturePass())
    val selectedFeaturePass: StateFlow<FeaturePass?> = _selectedFeaturePass.asStateFlow()

    private val _isLoadingPasses = MutableStateFlow(false)
    val isLoadingPasses: StateFlow<Boolean> = _isLoadingPasses.asStateFlow()

    private var countdownJob: Job? = null
    private val _loadingState = MutableStateFlow<LoadingState>(LoadingState.Idle)
    val loadingState: StateFlow<LoadingState> = _loadingState.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage

    init {
        observeActivePlans()
    }

    fun setFeatureCode(code: String, fetchPasses: Boolean = false) {
        if (_currentFeatureCode.value == code) return
        _currentFeatureCode.value = code

        _selectedFeaturePass.value = null
        paymentRepository.setSelectedFeaturePass(null)

        viewModelScope.launch {
            val plans = subscriptionRepository.activePlansFlow.first()
            updateFeatureLimits(plans, code)
        }

        if (fetchPasses) {
            fetchPassesAndLimits(code)
        }
    }

    private fun startCountdownTimer(limit: Long) {
        stopCountdownTimer()
        countdownJob = viewModelScope.launch {
            while (true) {
                val remainingTime = limit - System.currentTimeMillis()
                if (remainingTime <= 0) {
                    _unlimitedLimit.value = 0L
                    break
                } else {
                    _unlimitedLimit.value = remainingTime
                }
                delay(1000L)
            }
        }
    }

    private fun stopCountdownTimer() {
        countdownJob?.cancel()
        countdownJob = null
    }

    fun setChosenPass(pass: FeaturePass) {
        paymentRepository.setSelectedFeaturePass(pass)
        _selectedFeaturePass.value = if (_selectedFeaturePass.value == pass) null else pass
    }

    fun retryFetchPasses() {
        _currentFeatureCode.value?.let { code ->
            fetchPassesAndLimits(code)
        } ?: run {
            _errorMessage.value = "No feature selected. Please select a feature first."
        }
    }

    private fun observeActivePlans() {
        viewModelScope.launch {
            subscriptionRepository.activePlansFlow.collect { plans ->
                val currentCode = _currentFeatureCode.value
                if (currentCode != null) {
                    updateFeatureLimits(plans, currentCode)
                }
            }
        }
    }

    private fun fetchPassesAndLimits(featureCode: String) {
        viewModelScope.launch {
            _isLoadingPasses.value = true
            try {
                val feature = featureRepository.fetchFeatureByCode(featureCode)
                    ?: throw Exception("Feature not found.")

                _currentFeature.value = feature
                paymentRepository.setSelectedFeature(feature)

                _availablePasses.value = featurePassRepository.getPassesForFeatureId(feature.id)

                val plans = subscriptionRepository.activePlansFlow.first()
                updateFeatureLimits(plans, featureCode)
            } catch (_: UnknownHostException) {
                _errorMessage.value =
                    "No internet connection. Please make sure your phone has active internet connection."
            } catch (e: Exception) {
                _errorMessage.value = e.message ?: "An error occurred while loading passes."
            } finally {
                _isLoadingPasses.value = false
            }
        }
    }

    private fun updateFeatureLimits(plans: List<Subscription>, featureCode: String) {
        val unlimitedPlan = plans.firstOrNull {
            it.featureCode == featureCode && it.type == SubscriptionType.UNLIMITED && !it.isExpired()
        }

        if (unlimitedPlan != null) {
            startCountdownTimer(unlimitedPlan.limit)
        } else {
            stopCountdownTimer()
            _unlimitedLimit.value = 0L
        }

        val limitedPlan = plans.firstOrNull {
            it.featureCode == featureCode && it.type == SubscriptionType.LIMITED && it.limit > 0
        }

        _limitedLimit.value = limitedPlan?.limit ?: 0L
    }
}