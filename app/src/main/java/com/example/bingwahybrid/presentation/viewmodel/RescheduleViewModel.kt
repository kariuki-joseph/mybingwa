package com.example.bingwahybrid.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bingwahybrid.data.enums.RepeatInterval
import com.example.bingwahybrid.data.enums.TransactionStatus
import com.example.bingwahybrid.domain.model.Customer
import com.example.bingwahybrid.domain.model.Offer
import com.example.bingwahybrid.domain.model.Transaction
import com.example.bingwahybrid.domain.usecase.CreateScheduledTransactionUseCase
import com.example.bingwahybrid.domain.usecase.DecrementCustomerBalanceUseCase
import com.example.bingwahybrid.domain.usecase.DialUssdUseCase
import com.example.bingwahybrid.domain.usecase.FormatUssdUseCase
import com.example.bingwahybrid.domain.usecase.GetCustomerBalanceUseCase
import com.example.bingwahybrid.domain.usecase.ObserveOffersUseCase
import com.example.bingwahybrid.domain.usecase.UpdateTransactionStatusUseCase
import com.example.bingwahybrid.presentation.dto.TransactionDTO
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class RescheduleViewModel @Inject constructor(
    private val dialUssdUseCase: DialUssdUseCase,
    private val formatUssdUseCase: FormatUssdUseCase,
    private val observeOffersUseCase: ObserveOffersUseCase,
    private val createScheduledTransactionUseCase: CreateScheduledTransactionUseCase,
    private val decrementCustomerBalanceUseCase: DecrementCustomerBalanceUseCase,
    private val getCustomerBalanceUseCase: GetCustomerBalanceUseCase,
    private val updateTransactionStatusUseCase: UpdateTransactionStatusUseCase,
) : ViewModel() {
    val offers: StateFlow<List<Offer>> = observeOffersUseCase.offers

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    private val _selectedOffer = MutableStateFlow<Offer?>(null)
    val selectedOffer: StateFlow<Offer?> = _selectedOffer.asStateFlow()

    private val _rescheduleSuccess = MutableStateFlow(false)
    val rescheduleSuccess: StateFlow<Boolean> = _rescheduleSuccess.asStateFlow()

    private val _autoRepeat = MutableStateFlow(false)
    val autoRepeat: StateFlow<Boolean> = _autoRepeat.asStateFlow()

    private val _dateTime = MutableStateFlow(Calendar.getInstance().timeInMillis)
    val dateTime: StateFlow<Long> = _dateTime.asStateFlow()

    private val _repeatCount = MutableStateFlow("")
    val repeatCount: StateFlow<String> = _repeatCount.asStateFlow()

    private val _repeatIntervalUnit = MutableStateFlow(RepeatInterval.DAY)
    val repeatIntervalUnit: StateFlow<RepeatInterval> = _repeatIntervalUnit.asStateFlow()

    private var _transactionDetails: TransactionDTO? = null

    private var customerBalance = 0

    val repeatIntervals = listOf(
        RepeatInterval.MINUTE,
        RepeatInterval.HOUR,
        RepeatInterval.DAY,
        RepeatInterval.WEEK,
        RepeatInterval.MONTH
    )

    init {
        loadOffers()
    }

    private fun loadOffers() {
        viewModelScope.launch {
            observeOffersUseCase.refreshOffers()
        }
    }

    fun setTransactionDetails(transactionDetails: TransactionDTO) {
        _transactionDetails = transactionDetails
        getCustomerBalance(transactionDetails.customer)
    }

    private fun getCustomerBalance(customer: Customer) {
        viewModelScope.launch {
            customerBalance = getCustomerBalanceUseCase(customer)
        }
    }

    fun selectOffer(offer: Offer) {
        _selectedOffer.value = offer
    }

    fun setDateTime(timeInMillis: Long) {
        _dateTime.value = timeInMillis
    }

    fun setAutoRepeat(autoRepeat: Boolean) {
        _autoRepeat.value = autoRepeat
    }

    fun setRepeatCount(newValue: String) {
        _repeatCount.value = newValue
    }

    fun setRepeatUnit(interval: RepeatInterval) {
        _repeatIntervalUnit.value = interval
    }

    fun resetSnackbar() {
        _snackbarMessage.value = null
    }

    fun rescheduleOffer() {
        if (_selectedOffer.value == null) {
            _snackbarMessage.value = "Please select an offer first"
            return
        }

        _selectedOffer.value?.let { offer ->
            val customer = _transactionDetails?.customer ?: return
            val originalTransaction = _transactionDetails?.transaction ?: return
            val startTime = dateTime.value
            val ussdCode = formatUssdUseCase(offer.ussdCode, customer.phone)

            if (!autoRepeat.value) {
                try {
                    if (customerBalance < offer.price) {
                        throw Exception("Insufficient funds. Available customer account balance is Ksh. $customerBalance")
                    }

                    val scheduledTransaction = Transaction(
                        id = UUID.randomUUID(),
                        amount = offer.price,
                        time = startTime,
                        mpesaMessage = "",
                        responseMessage = "",
                        status = TransactionStatus.SCHEDULED,
                        customer = customer,
                        offer = offer
                    )

                    viewModelScope.launch {
                        dialUssdUseCase(ussdCode, "${scheduledTransaction.id}", startTime)
                        decrementCustomerBalanceUseCase(customer, offer.price)
                        customerBalance -= offer.price
                        updateTransactionStatusUseCase(
                            originalTransaction.id, TransactionStatus.SCHEDULED
                        )
                        createScheduledTransactionUseCase(originalTransaction, scheduledTransaction)
                        _rescheduleSuccess.value = true
                        _snackbarMessage.value = "Offer rescheduled successfully"
                    }
                } catch (e: Exception) {
                    _rescheduleSuccess.value = false
                    _snackbarMessage.value = e.message
                }
                return
            }

            // schedule with auto-repeat
            if (repeatCount.value.isEmpty()) {
                _snackbarMessage.value = "Please select the repeat durations"
                return
            }

            val calendar = Calendar.getInstance().apply { timeInMillis = startTime }

            viewModelScope.launch {
                var customerBalance = getCustomerBalanceUseCase(customer)
                try {
                    for (i in 0 until repeatCount.value.toInt()) {
                        if (customerBalance < offer.price) {
                            throw Exception("Customer balance too low to schedule the selected offer. Customer balance: Ksh. $customerBalance")
                        }

                        val scheduledTransaction = Transaction(
                            id = UUID.randomUUID(),
                            amount = offer.price,
                            time = calendar.timeInMillis,
                            mpesaMessage = originalTransaction.mpesaMessage,
                            responseMessage = "",
                            status = TransactionStatus.SCHEDULED,
                            customer = customer,
                            offer = offer
                        )

                        createScheduledTransactionUseCase(originalTransaction, scheduledTransaction)
                        dialUssdUseCase(
                            ussdCode, scheduledTransaction.id.toString(), calendar.timeInMillis
                        )
                        decrementCustomerBalanceUseCase(customer, offer.price)
                        customerBalance -= offer.price

                        when (repeatIntervalUnit.value) {
                            RepeatInterval.MINUTE -> calendar.add(Calendar.MINUTE, 1)
                            RepeatInterval.HOUR -> calendar.add(Calendar.HOUR, 1)
                            RepeatInterval.DAY -> calendar.add(Calendar.DAY_OF_YEAR, 1)
                            else -> calendar.add(Calendar.MONTH, 1)
                        }
                    }

                    updateTransactionStatusUseCase(
                        originalTransaction.id, TransactionStatus.SCHEDULED
                    )
                    _rescheduleSuccess.value = true
                    _snackbarMessage.value = "Offer rescheduled successfully"
                } catch (e: Exception) {
                    _rescheduleSuccess.value = false
                    _snackbarMessage.value = e.message
                }
            }
        }
    }
}