package com.example.bingwahybrid.presentation.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bingwahybrid.domain.enums.LoadingState
import com.example.bingwahybrid.domain.enums.SubscriptionType
import com.example.bingwahybrid.domain.enums.TransactionType
import com.example.bingwahybrid.domain.model.Agent
import com.example.bingwahybrid.domain.model.SubscriptionPackage
import com.example.bingwahybrid.domain.model.Transaction
import com.example.bingwahybrid.domain.repository.AuthRepository
import com.example.bingwahybrid.domain.repository.OfferRepository
import com.example.bingwahybrid.domain.repository.PaymentRepository
import com.example.bingwahybrid.domain.repository.SubscriptionPlanRepository
import com.example.bingwahybrid.domain.usecase.AddSubscriptionUseCase
import com.example.bingwahybrid.domain.usecase.DialUssdUseCase
import com.example.bingwahybrid.domain.usecase.GetOrCreateCustomerUseCase
import com.example.bingwahybrid.domain.usecase.ObserveTransactionStatusUseCase
import com.example.bingwahybrid.domain.usecase.socket.ObserveWebsocketMessages
import com.example.bingwahybrid.domain.usecase.subscriptions.GetSubscriptionPackageUseCase
import com.example.bingwahybrid.domain.utils.isInsufficientBalanceResponse
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import java.net.UnknownHostException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

private const val TAG = "MakePaymentViewModel"

@HiltViewModel
class MakePaymentViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val getSubscriptionPackageUseCase: GetSubscriptionPackageUseCase,
    private val observeWebsocketMessages: ObserveWebsocketMessages,
    private val paymentRepository: PaymentRepository,
    private val dialUssdUseCase: DialUssdUseCase,
    private val getOrCreateCustomerUseCase: GetOrCreateCustomerUseCase,
    private val addSubscriptionUseCase: AddSubscriptionUseCase,
    private val subscriptionPlanRepository: SubscriptionPlanRepository,
    private val offerRepository: OfferRepository,
    private val observeTransactionStatusUseCase: ObserveTransactionStatusUseCase,
) : ViewModel() {
    private var observeTransactionJob: Job? = null

    private val agent: StateFlow<Agent?> = authRepository.agent

    private val _mpesaNumber = MutableStateFlow("")
    val mpesaNumber: StateFlow<String> = _mpesaNumber.asStateFlow()

    private val _showConfirmationDialog = MutableStateFlow(false)
    val showConfirmationDialog: StateFlow<Boolean> = _showConfirmationDialog

    private val _showStkSuccessDialog = MutableStateFlow(false)
    val showStkSuccessDialog: StateFlow<Boolean> = _showStkSuccessDialog.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _loadingState = MutableStateFlow<LoadingState>(LoadingState.Idle)
    val loadingState: StateFlow<LoadingState> = _loadingState.asStateFlow()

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

    private val _subscription = MutableStateFlow(paymentRepository.getSubscription())
    val subscriptionPackage: StateFlow<SubscriptionPackage?> = _subscription

    private val _subscriptionSuccess = MutableStateFlow(false)
    val subscriptionSuccess: StateFlow<Boolean> = _subscriptionSuccess

    private val _subscriptionMessage = MutableStateFlow("")
    val subscriptionMessage: StateFlow<String> = _subscriptionMessage

    init {
        getAgent()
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
        _isAwaitingPayment.value = false
    }

    fun onPayViaStkPushChanged(payViaStkPush: Boolean) {
        _payViaStkPush.value = payViaStkPush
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


    private fun getAgent() {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                authRepository.getLoggedInAgent()
            } catch (e: Exception) {
                _errorMessage.value = e.message.toString()
            }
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
            val subscription = _subscription.value?.id?.let { getSubscriptionPackageUseCase(it) }
                ?: throw Exception("Please select subscription package first")
            try {
                _isLoading.value = true
//                subscribeToPackageUseCase(subscription, mpesaNumber.value)D
                _isLoading.value = false
                _showConfirmationDialog.value = false
                _showStkSuccessDialog.value = true

                observePaymentStatus { status ->
                    CoroutineScope(Dispatchers.IO).launch {
                        if (status == 1) {
                            Log.d(TAG, "Payment successful, adding subscription")
                            addSubscriptionUseCase(subscription)
                        } else {
                            Log.d(TAG, "Payment not successful. Cannot add to subscription")
                        }
                    }
                }
            } catch (e: Exception) {
                _isLoading.value = false
                _isAwaitingPayment.value = false
                _showConfirmationDialog.value = false
                _mpesaTextFieldError.value = true
                _mpesaTextFieldErrorMessage.value =
                    e.message ?: "Error subscribing to package. Please try again"
                e.printStackTrace()
            }
        }
    }

    private fun observePaymentStatus(callback: (status: Int) -> Unit) {
        observeWebsocketMessages("PAYMENT_STATUS") { status ->
            Log.d(TAG, "Payment Status changed to $status")
            callback(status.toInt())
        }
    }

    fun payWithAirtime() {
        val subscription = subscriptionPackage.value
        val agent = agent.value

        if (subscription == null) {
            _errorMessage.value = "Please select a subscription plan first"
            return
        }

        if (agent == null) {
            _errorMessage.value = "You need to be logged in to renew subscription"
            return
        }

        viewModelScope.launch(Dispatchers.IO) {
            try {
                _loadingState.value = LoadingState.Loading
                _subscriptionSuccess.value = false
                val adminPhone = paymentRepository.getAdminSubscriptionNumber()
                val customer = getOrCreateCustomerUseCase(adminPhone, "Admin")
                val subscriptionOffer = offerRepository.createSubscriptionOffer(subscription.price)
                val subscriptionTransaction = Transaction(
                    amount = subscription.price,
                    customer = customer,
                    type = TransactionType.SUBSCRIPTION_RENEWAL,
                    offer = subscriptionOffer
                )

                dialUssdUseCase(subscriptionTransaction)

                observeTransactionJob?.cancel()
                observeTransactionJob =
                    observeTransactionStatusUseCase(subscriptionTransaction.id)
                        .onEach { (success, message) ->
                            Log.d(TAG, "Subscription Success: $success, $message")
                            _subscriptionSuccess.value = success
                            if (success) {
                                _loadingState.value = LoadingState.Success(message)

                                viewModelScope.launch(Dispatchers.IO) {
                                    try {
                                        addSubscriptionUseCase(subscription)
                                        val updatedPlan =
                                            subscriptionPlanRepository.getAllPlans()
                                                .find { it.type == subscription.type }

                                        if (updatedPlan != null) {
                                            _subscriptionMessage.value =
                                                getSubscriptionMessage(
                                                    subscription,
                                                    updatedPlan.limit
                                                )
                                        }
                                    } catch (e: Exception) {
                                        Log.e(TAG, e.message.toString())
                                        _errorMessage.value = e.message
                                    }
                                }

                            } else {
                                val errorMsg =
                                    if (isInsufficientBalanceResponse(message)) "Insufficient airtime balance to complete your subscription" else message
                                _errorMessage.value = errorMsg
                                _loadingState.value = LoadingState.Failure(errorMsg)
                            }

                            observeTransactionJob?.cancel()
                        }
                        .launchIn(viewModelScope)
            } catch (e: UnknownHostException) {
                val errorMessage = "Unable to complete your subscription. Ensure your phone has an active internet connection."
                _loadingState.value = LoadingState.Failure(errorMessage)
                _errorMessage.value = errorMessage
            } catch (e: Exception) {
                Log.e(TAG, e.toString())
                _loadingState.value = LoadingState.Failure(e.message.toString())
                _errorMessage.value = e.message
            }
        }
    }

    fun resetSnackbarMessage() {
        _errorMessage.value = null
    }

    private fun getSubscriptionMessage(
        subscription: SubscriptionPackage,
        updatedLimit: Long,
    ): String {
        return when (subscription.type) {
            SubscriptionType.LIMITED -> {
                "Thank you for purchasing ${subscription.limit.toInt()} token${if (subscription.limit.toInt() > 1) "s" else ""}. " +
                        "Your new token balance is $updatedLimit."
            }

            else -> {
                val dateFormatter =
                    SimpleDateFormat("MMMM dd yyyy 'at' HH:mm:ss", Locale.getDefault())
                val formattedDate = dateFormatter.format(Date(updatedLimit))
                "Thank you for subscribing to ${subscription.name}. This plan will will be active till $formattedDate"
            }
        }
    }

}