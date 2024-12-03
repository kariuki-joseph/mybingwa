package com.example.bingwahybrid.presentation.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bingwahybrid.domain.model.Agent
import com.example.bingwahybrid.domain.repository.AuthRepository
import com.example.bingwahybrid.domain.usecase.UpdateActiveSubscriptionUseCase
import com.example.bingwahybrid.domain.usecase.socket.ObserveWebsocketMessages
import com.example.bingwahybrid.domain.usecase.subscriptions.GetSubscriptionUseCase
import com.example.bingwahybrid.domain.usecase.subscriptions.SubscribeToPackageUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID
import javax.inject.Inject

private const val TAG = "MakePaymentViewModel"

@HiltViewModel
class MakePaymentViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val subscribeToPackageUseCase: SubscribeToPackageUseCase,
    private val getSubscriptionUseCase: GetSubscriptionUseCase,
    private val observeWebsocketMessages: ObserveWebsocketMessages,
    private val updateActiveSubscriptionUseCase: UpdateActiveSubscriptionUseCase
) : ViewModel() {
    private val _amount = MutableStateFlow(0)
    private val agent: StateFlow<Agent?> = authRepository.agent

    private val _mpesaNumber = MutableStateFlow("")
    val mpesaNumber: StateFlow<String> = _mpesaNumber.asStateFlow()

    private val _showConfirmationDialog = MutableStateFlow(false)
    val showConfirmationDialog: StateFlow<Boolean> = _showConfirmationDialog.asStateFlow()

    private val _showStkSuccessDialog = MutableStateFlow(false)
    val showStkSuccessDialog: StateFlow<Boolean> = _showStkSuccessDialog.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _payViaStkPush = MutableStateFlow(true)
    val payViaStkPush: StateFlow<Boolean> = _payViaStkPush.asStateFlow()

    private val _mpesaTextFieldError = MutableStateFlow(false)
    val mpesaTextFieldError: StateFlow<Boolean> = _mpesaTextFieldError.asStateFlow()

    private val _mpesaTextFieldErrorMessage = MutableStateFlow("")
    val mpesaTextFieldErrorMessage: StateFlow<String> = _mpesaTextFieldErrorMessage.asStateFlow()

    private val _isAwaitingPayment = MutableStateFlow(false)
    val isAwaitingPayment: StateFlow<Boolean> = _isAwaitingPayment

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage

    private var subscriptionId: String = ""

    init {
        getAgentPhoneNumber()
        observePaymentStatus()
    }

    fun onMpesaNumberChanged(number: String) {
        if (_mpesaTextFieldError.value) {
            _mpesaTextFieldError.value = false
            _mpesaTextFieldErrorMessage.value = ""
        }

        _mpesaNumber.value = number
    }

    fun onShowConfirmationDialogChanged(show: Boolean) {
        _showConfirmationDialog.value = show
    }

    fun onPayViaStkPushChanged(payViaStkPush: Boolean) {
        _payViaStkPush.value = payViaStkPush
    }

    fun setAmount(amount: Int) {
        _amount.value = amount
    }

    fun setSubscriptionId(subscriptionId: String) {
        this.subscriptionId = subscriptionId
    }

    fun onShowStkStatusDialogChanged(show: Boolean) {
        _showStkSuccessDialog.value = show
    }

    fun verifyInputs(): Boolean {
        if (mpesaNumber.value.isEmpty()) {
            _mpesaTextFieldError.value = true
            _mpesaTextFieldErrorMessage.value = "Mpesa number is required"
            return false
        }
        if (mpesaNumber.value.length <= 9 || mpesaNumber.value.length > 13) {
            _mpesaTextFieldError.value = true
            _mpesaTextFieldErrorMessage.value = "Mpesa number is invalid"
            return false
        }

        return true
    }


    private fun getAgentPhoneNumber() {
        viewModelScope.launch(Dispatchers.IO) {
            authRepository.fetchAgent()
        }

        agent.onEach { agent ->
            if (agent != null) {
                _mpesaNumber.value = agent.phoneNumber
            }
        }.launchIn(viewModelScope)
    }

    fun initiatePayment() {
        if (mpesaNumber.value.isEmpty()) {
            _mpesaTextFieldError.value = true
            _mpesaTextFieldErrorMessage.value = "Mpesa number is required"
            return
        }

        viewModelScope.launch(Dispatchers.IO) {
            _isLoading.value = true
            val subscription = getSubscriptionUseCase(UUID.fromString(subscriptionId))
                ?: throw Exception("Please select subscription package first")
            try {
                subscribeToPackageUseCase(subscription, mpesaNumber.value)
                _isAwaitingPayment.value = true
                _isLoading.value = false
            } catch (e: Exception) {
                _isLoading.value = false
                _showConfirmationDialog.value = false
                _mpesaTextFieldError.value = true
                _mpesaTextFieldErrorMessage.value =
                    e.message ?: "Error subscribing to package. Please try again"
                e.printStackTrace()
            }
        }
    }

    private fun observePaymentStatus() {
        observeWebsocketMessages("PAYMENT_STATUS") { status ->
            viewModelScope.launch {
                _isAwaitingPayment.value = false
                _showConfirmationDialog.value = false

                if (status.toInt() == 1) {
                    _showStkSuccessDialog.value = true
                    withContext(Dispatchers.IO){
                        updateActiveSubscriptionUseCase()
                    }
                } else {
                    _errorMessage.value =
                        "Payment could not complete successfully. Please try again"
                }
            }
        }
    }
}