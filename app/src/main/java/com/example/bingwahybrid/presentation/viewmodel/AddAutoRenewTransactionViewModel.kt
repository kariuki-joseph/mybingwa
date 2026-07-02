package com.example.bingwahybrid.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bingwahybrid.domain.enums.RenewInterval
import com.example.bingwahybrid.domain.enums.RescheduleMode
import com.example.bingwahybrid.domain.enums.TransactionStatus
import com.example.bingwahybrid.domain.offers.model.Offer
import com.example.bingwahybrid.domain.model.RescheduleInfo
import com.example.bingwahybrid.domain.model.Transaction
import com.example.bingwahybrid.domain.offers.repository.OfferRepository
import com.example.bingwahybrid.domain.transactions.usecases.CreateTransactionUseCase
import com.example.bingwahybrid.domain.transactions.engine.DialUssdUseCase
import com.example.bingwahybrid.domain.customers.usecases.GetOrCreateCustomerUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class AddAutoRenewTransactionViewModel @Inject constructor(
    private val dialUssdUseCase: DialUssdUseCase,
    private val createTransactionUseCase: CreateTransactionUseCase,
    private val getOrCreateCustomerUseCase: GetOrCreateCustomerUseCase,
    private val offerRepository: OfferRepository
) : ViewModel() {
    val offers: StateFlow<List<Offer>> = offerRepository.offers.stateIn(viewModelScope,
        SharingStarted.WhileSubscribed(500), emptyList())

    private val _snackBarMessage = MutableStateFlow<String?>(null)
    val snackBarMessage: StateFlow<String?> = _snackBarMessage.asStateFlow()

    private val _customerPhone = MutableStateFlow("")
    val customerPhone: StateFlow<String> = _customerPhone.asStateFlow()

    private val _rescheduleSuccess = MutableStateFlow(false)
    val rescheduleSuccess: StateFlow<Boolean> = _rescheduleSuccess.asStateFlow()

    private var renewCount = 0
    private var renewInterval = RenewInterval.DAY

    fun resetSnackBarMessage() {
        _snackBarMessage.value = null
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
            _snackBarMessage.value = "Please enter a valid phone number"
            return
        }

        if (offer == null) {
            _snackBarMessage.value = "Please select an offer first"
            return
        }

        if (diff < 0) {
            _snackBarMessage.value = "You can only schedule to a future date"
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
                    _snackBarMessage.value = "Offer scheduled successfully"
                } catch (e: Exception) {
                    _rescheduleSuccess.value = false
                    _snackBarMessage.value = e.message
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
                _snackBarMessage.value = "Offer scheduled successfully"
            } catch (e: Exception) {
                _rescheduleSuccess.value = false
                _snackBarMessage.value = e.message
            }
        }
    }
}