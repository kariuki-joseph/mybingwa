package com.example.bingwahybrid.presentation.subscriptions.viewmodels

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bingwahybrid.domain.enums.LoadingState
import com.example.bingwahybrid.domain.enums.SubscriptionType
import com.example.bingwahybrid.domain.enums.TransactionType
import com.example.bingwahybrid.domain.features.model.FeaturePass
import com.example.bingwahybrid.domain.auth.models.Agent
import com.example.bingwahybrid.domain.model.Transaction
import com.example.bingwahybrid.domain.subscriptions.repository.SubscriptionRepository
import com.example.bingwahybrid.domain.auth.repository.AuthRepository
import com.example.bingwahybrid.domain.offers.repository.OfferRepository
import com.example.bingwahybrid.domain.subscriptions.repository.PaymentRepository
import com.example.bingwahybrid.domain.transactions.engine.DialUssdUseCase
import com.example.bingwahybrid.domain.customers.usecases.GetOrCreateCustomerUseCase
import com.example.bingwahybrid.domain.transactions.usecases.ObserveTransactionStatusUseCase
import com.example.bingwahybrid.domain.sms.utils.isInsufficientBalanceResponse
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
class SubscriptionPaymentViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val paymentRepository: PaymentRepository,
    private val dialUssdUseCase: DialUssdUseCase,
    private val getOrCreateCustomerUseCase: GetOrCreateCustomerUseCase,
    private val subscriptionRepository: SubscriptionRepository,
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

    private val _featurePass = MutableStateFlow(paymentRepository.getSelectedFeaturePass())
    val featurePass: StateFlow<FeaturePass?> = _featurePass.asStateFlow()

    private val _subscriptionMessage = MutableStateFlow("")
    val subscriptionMessage: StateFlow<String> = _subscriptionMessage

    fun payWithAirtime() {
        val featurePass = featurePass.value
        val feature = paymentRepository.getSelectedFeature()
        val agent = agent.value

        if (feature == null) {
            _errorMessage.value = "Please select a feature first"
            return
        }

        if (featurePass == null) {
            _errorMessage.value = "Please select a feature pass first"
            return
        }

        if (agent == null) {
            _errorMessage.value = "You need to be logged in to renew subscription"
            return
        }

        viewModelScope.launch(Dispatchers.IO) {
            try {
                _loadingState.value = LoadingState.Loading
                val adminPhone = paymentRepository.getAdminSubscriptionNumber()
                val customer = getOrCreateCustomerUseCase(adminPhone, "Admin")
                val subscriptionOffer = offerRepository.createSubscriptionOffer(featurePass.price)
                val subscriptionTransaction = Transaction(
                    amount = featurePass.price,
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
                                        val subscription =
                                            subscriptionRepository.subscribe(feature, featurePass)
                                        _subscriptionMessage.value =
                                            getSubscriptionMessage(
                                                featurePass,
                                                subscription.limit
                                            )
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
                    "No internet connection. Please connect to the internet to complete your subscription."
                _loadingState.value = LoadingState.Failure(errorMessage)
                _errorMessage.value = errorMessage
            } catch (e: Exception) {
                Log.e(TAG, e.toString())
                _loadingState.value = LoadingState.Failure(e.message.toString())
                _errorMessage.value = e.message
            }
        }
    }

    fun resetSnackBarMessage() {
        _errorMessage.value = null
    }

    private fun getSubscriptionMessage(
        featurePass: FeaturePass,
        updatedLimit: Long,
    ): String {
        return when (featurePass.type) {
            SubscriptionType.LIMITED -> {
                "Thank you for purchasing ${featurePass.limit.toInt()} token${if (featurePass.limit.toInt() > 1) "s" else ""}. " +
                        "Your new token balance is $updatedLimit."
            }

            else -> {
                val dateFormatter =
                    SimpleDateFormat("MMMM dd yyyy 'at' HH:mm:ss", Locale.getDefault())
                val formattedDate = dateFormatter.format(Date(updatedLimit))
                "Thank you for subscribing to ${featurePass.name}. This plan will be active till $formattedDate"
            }
        }
    }

}