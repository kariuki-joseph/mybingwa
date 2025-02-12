package com.example.bingwahybrid.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bingwahybrid.domain.enums.RenewInterval
import com.example.bingwahybrid.domain.enums.RescheduleMode
import com.example.bingwahybrid.domain.enums.TransactionStatus
import com.example.bingwahybrid.domain.model.Offer
import com.example.bingwahybrid.domain.model.RescheduleInfo
import com.example.bingwahybrid.domain.model.Transaction
import com.example.bingwahybrid.domain.usecase.CreateTransactionUseCase
import com.example.bingwahybrid.domain.usecase.DialUssdUseCase
import com.example.bingwahybrid.domain.usecase.GetOrCreateCustomerUseCase
import com.example.bingwahybrid.domain.usecase.ObserveOffersUseCase
import com.example.bingwahybrid.domain.usecase.RescheduleTransactionUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class AddAutoRenewTransactionViewModel @Inject constructor(
    private val dialUssdUseCase: DialUssdUseCase,
    private val observeOffersUseCase: ObserveOffersUseCase,
    private val createTransactionUseCase: CreateTransactionUseCase,
    private val rescheduleTransactionUseCase: RescheduleTransactionUseCase,
    private val getOrCreateCustomerUseCase: GetOrCreateCustomerUseCase,
) : ViewModel() {
    val offers: StateFlow<List<Offer>> = observeOffersUseCase.offers

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    private val _customerPhone = MutableStateFlow("")
    val customerPhone: StateFlow<String> = _customerPhone.asStateFlow()

    private val _rescheduleSuccess = MutableStateFlow(false)
    val rescheduleSuccess: StateFlow<Boolean> = _rescheduleSuccess.asStateFlow()

    private var renewCount = 0
    private var renewInterval = RenewInterval.DAY

    init {
        loadOffers()
    }

    private fun loadOffers() {
        viewModelScope.launch {
            observeOffersUseCase.refreshOffers()
        }
    }

    fun resetSnackbarMessage() {
        _snackbarMessage.value = null
    }

    fun onCustomerPhoneChanged(phone: String) {
        _customerPhone.value = phone
    }

    fun onAutoRenew(renewCount: Int, interval: RenewInterval) {
        this.renewCount = renewCount
        this.renewInterval = interval
    }

    fun scheduleTransaction(offer: Offer?, time: Long) {
        val currentTime = System.currentTimeMillis()
        val diff = time - currentTime

        if (customerPhone.value.isBlank() || !customerPhone.value.matches(Regex("^[0-9]{10,15}$"))) {
            _snackbarMessage.value = "Please enter a valid phone number"
            return
        }

        if (offer == null) {
            _snackbarMessage.value = "Please select an offer first"
            return
        }

        if (diff < 0) {
            _snackbarMessage.value = "You can only schedule to a future date"
            return
        }
        val autoRenew = renewCount != 0

        if (!autoRenew) {
            viewModelScope.launch {
                try {
                    val customer =
                        getOrCreateCustomerUseCase(customerPhone.value, customerPhone.value)
                    val transaction = Transaction(
                        amount = offer.price,
                        mpesaMessage = "Unavailable: Reason= Scheduled transaction",
                        status = TransactionStatus.RESCHEDULED,
                        customer = customer,
                        offer = offer,
                        rescheduleInfo = RescheduleInfo(time = time)
                    )
                    createTransactionUseCase(transaction)
                    dialUssdUseCase(transaction, time)
                    _rescheduleSuccess.value = true
                    _snackbarMessage.value = "Offer scheduled successfully"
                } catch (e: Exception) {
                    _rescheduleSuccess.value = false
                    _snackbarMessage.value = e.message
                }
            }
            return
        }

        val calendar = Calendar.getInstance().apply { timeInMillis = time }

        viewModelScope.launch {
            try {
                val customer = getOrCreateCustomerUseCase(customerPhone.value, customerPhone.value)
                val parentTransaction = Transaction(
                    amount = offer.price,
                    mpesaMessage = "Unavailable: Reason= Scheduled transaction",
                    responseMessage = "Unavailable: Reason = Scheduled Transaction",
                    status = TransactionStatus.RESCHEDULED,
                    customer = customer,
                    offer = null,
                )

                createTransactionUseCase(parentTransaction)

                for (i in 0 until renewCount) {
                    val scheduledTransaction = Transaction(
                        id = UUID.randomUUID(),
                        amount = offer.price,
                        time = System.currentTimeMillis(),
                        mpesaMessage = "Unavailable: Reason - Auto-Renew",
                        responseMessage = "",
                        status = TransactionStatus.SCHEDULED,
                        customer = customer,
                        offer = offer,
                        rescheduleInfo = RescheduleInfo(
                            parentTransactionId = parentTransaction.id,
                            time = calendar.timeInMillis,
                            rescheduleMode = RescheduleMode.AUTO_RENEW
                        )
                    )

                    createTransactionUseCase(scheduledTransaction)
                    dialUssdUseCase(
                        scheduledTransaction,
                        calendar.timeInMillis,
                    )

                    when (renewInterval) {
                        RenewInterval.MINUTE -> calendar.add(Calendar.MINUTE, 1)
                        RenewInterval.HOUR -> calendar.add(Calendar.HOUR, 1)
                        RenewInterval.DAY -> calendar.add(Calendar.DAY_OF_YEAR, 1)
                        else -> calendar.add(Calendar.MONTH, 1)
                    }
                }

                _rescheduleSuccess.value = true
                _snackbarMessage.value = "Offer scheduled successfully"
            } catch (e: Exception) {
                _rescheduleSuccess.value = false
                _snackbarMessage.value = e.message
            }
        }
    }
}