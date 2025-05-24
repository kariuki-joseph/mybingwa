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
import com.example.bingwahybrid.domain.utils.isInsufficientBalanceResponse
import dagger.hilt.android.lifecycle.HiltViewModel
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

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _loadingState = MutableStateFlow<LoadingState>(LoadingState.Idle)
    val loadingState: StateFlow<LoadingState> = _loadingState.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage

    private val _subscription = MutableStateFlow(paymentRepository.getSubscription())
    val subscriptionPackage: StateFlow<SubscriptionPackage?> = _subscription

    private val _subscriptionMessage = MutableStateFlow("")
    val subscriptionMessage: StateFlow<String> = _subscriptionMessage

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
                addSubscriptionUseCase(subscription)
                _loadingState.value = LoadingState.Loading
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
                            if (success) {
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

                                        _loadingState.value = LoadingState.Success(message)
                                    } catch (e: Exception) {
                                        Log.e(TAG, e.message.toString())
                                        _errorMessage.value = e.message
                                        _loadingState.value =
                                            LoadingState.Failure(e.message.toString())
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
                observeTransactionJob?.cancel()
                val errorMessage =
                    "Unable to complete your subscription. Ensure your phone has an active internet connection."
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