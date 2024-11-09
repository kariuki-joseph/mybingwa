package com.example.bingwahybrid.presentation.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bingwahybrid.data.enums.RepeatInterval
import com.example.bingwahybrid.domain.model.MpesaMessage
import com.example.bingwahybrid.domain.model.Offer
import com.example.bingwahybrid.domain.model.Transaction
import com.example.bingwahybrid.domain.repository.OfferRepository
import com.example.bingwahybrid.domain.services.interfaces.TransactionService
import com.example.bingwahybrid.domain.usecase.DialUssdUseCase
import com.example.bingwahybrid.domain.usecase.FormatUssdUseCase
import com.example.bingwahybrid.presentation.dto.TransactionDTO
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject

@HiltViewModel
class RescheduleViewModel @Inject constructor(
    private val offerRepository: OfferRepository,
    private val dialUssdUseCase: DialUssdUseCase,
    private val formatUssdUseCase: FormatUssdUseCase,
    private val transactionService: TransactionService,
) : ViewModel() {
    val offers: StateFlow<List<Offer>> = offerRepository.offers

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

    private val _repeatUnit = MutableStateFlow(RepeatInterval.DAY)
    val repeatUnit: StateFlow<RepeatInterval> = _repeatUnit.asStateFlow()

    private var _transactionDetails: TransactionDTO? = null

    val repeatDurations = listOf(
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
            offerRepository.getAllOffers()
        }
    }

    fun setTransactionDetails(transactionDetails: TransactionDTO) {
        _transactionDetails = transactionDetails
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

    fun rescheduleOffer() {
        Log.d("RescheduleViewModel", "Rescheduling offer")
        val ussdCode = _selectedOffer.value?.ussdCode ?: return
        val receiverPhone = _transactionDetails?.customer?.phone ?: return
        val transactionId = _transactionDetails?.transaction?.id ?: return
        val startTime = dateTime.value
        val formattedUssdCode = formatUssdUseCase(ussdCode, receiverPhone)

        if (!autoRepeat.value) {
            viewModelScope.launch {
                Log.d("RescheduleViewModel", "Scheduling one time ussd code")
                dialUssdUseCase(formattedUssdCode, transactionId, startTime)
                _rescheduleSuccess.value = true
            }
            return
        }

        // schedule with auto-repeat
        if(repeatCount.value.isEmpty()){
            _snackbarMessage.value = "Please select the repeat durations"
            return
        }

        val calendar = Calendar.getInstance().apply { timeInMillis = startTime }

        viewModelScope.launch {
            for (i in 0 until repeatCount.value.toInt()) {
                val time: Long = calendar.timeInMillis
                val smsMessage = MpesaMessage(
                    senderName = _transactionDetails!!.customer.name,
                    senderPhone = receiverPhone,
                    amount = _transactionDetails!!.transaction.amount,
                    message = _selectedOffer.value?.ussdCode ?: "",
                    time = time
                )

                val transaction: Transaction = transactionService.createTransaction(
                    customer = _transactionDetails!!.customer,
                    offer = _selectedOffer.value,
                    smsMessage = smsMessage
                )

                // schedule next ussd to run after 24 hours
                calendar.add(Calendar.MINUTE, 1)
            }

            _rescheduleSuccess.value = true
            _snackbarMessage.value = "Offer rescheduled successfully"
        }
    }

    fun setRepeatCount(newValue: String) {
        _repeatCount.value = newValue
    }

    fun setRepeatUnit(interval: RepeatInterval) {
        _repeatUnit.value = interval
    }

    fun resetSnackbar() {
        _snackbarMessage.value = null
    }
}