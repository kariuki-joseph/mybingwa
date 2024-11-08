package com.example.bingwahybrid.presentation.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bingwahybrid.data.enums.RepeatInterval
import com.example.bingwahybrid.data.model.MpesaMessage
import com.example.bingwahybrid.data.model.Offer
import com.example.bingwahybrid.data.model.Transaction
import com.example.bingwahybrid.presentation.dto.TransactionDTO
import com.example.bingwahybrid.data.repository.OfferRepository
import com.example.bingwahybrid.domain.services.UssdInterface
import com.example.bingwahybrid.domain.services.interfaces.TransactionService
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
    private val ussdInterface: UssdInterface,
    private val transactionService: TransactionService,
) : ViewModel() {
    val offers: StateFlow<List<Offer>> = offerRepository.offers

    private val _rescheduleSuccess = MutableStateFlow(false)
    val rescheduleSuccess: StateFlow<Boolean> = _rescheduleSuccess.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    private val _selectedOffer = MutableStateFlow<Offer?>(null)
    val selectedOffer: StateFlow<Offer?> = _selectedOffer.asStateFlow()

    private val _dateTime = MutableStateFlow(Calendar.getInstance().timeInMillis)
    val dateTime: StateFlow<Long> = _dateTime.asStateFlow()

    private val _autoRepeat = MutableStateFlow(false)
    val autoRepeat: StateFlow<Boolean> = _autoRepeat.asStateFlow()

    private val _intervalValue = MutableStateFlow(1)
    val intervalValue: StateFlow<Int> = _intervalValue.asStateFlow()

    private val _intervalUnit = MutableStateFlow(RepeatInterval.MINUTE)
    val intervalUnit: StateFlow<RepeatInterval> = _intervalUnit.asStateFlow()

    private val _repeatCount = MutableStateFlow(1)
    val repeatCount: StateFlow<Int> = _repeatCount.asStateFlow()

    private val _repeatUnit = MutableStateFlow(RepeatInterval.MINUTE)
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

    fun setIntervalUnit(interval: RepeatInterval) {
        _repeatUnit.value = interval
    }

    fun setIntervalValue(value: String) {
        _intervalValue.value = value.toInt()
    }

    fun rescheduleOffer() {
        Log.d("RescheduleViewModel", "Rescheduling offer")
        val ussdCode = _selectedOffer.value?.ussdCode ?: return
        val receiverPhone = _transactionDetails?.customer?.phone ?: return
        val transactionId = _transactionDetails?.transaction?.id ?: return
        val startTime = dateTime.value

        if (!autoRepeat.value) {
            viewModelScope.launch {
                Log.d("RescheduleViewModel", "Scheduling one time ussd code")
                ussdInterface.dialUssd(ussdCode, receiverPhone, transactionId, startTime)
                _rescheduleSuccess.value = true
            }
            return
        }

        // schedule with auto-repeat
        val intervalValue: Int = intervalValue.value
        val intervalUnit: RepeatInterval = intervalUnit.value
        val totalDuration: Int = repeatCount.value

        val intervalMillis = when (intervalUnit) {
            RepeatInterval.MINUTE -> intervalValue * 60 * 1000
            RepeatInterval.HOUR -> intervalValue * 60 * 60 * 1000
            RepeatInterval.DAY -> intervalValue * 24 * 60 * 60 * 1000
            RepeatInterval.WEEK -> intervalValue * 7 * 24 * 60 * 60 * 1000
            RepeatInterval.MONTH -> intervalValue * 30 * 24 * 60 * 60 * 1000
        }

        val totalDurationMillis = when (intervalUnit) {
            RepeatInterval.MINUTE -> totalDuration * 60 * 1000
            RepeatInterval.HOUR -> totalDuration * 60 * 60 * 1000
            RepeatInterval.DAY -> totalDuration * 24 * 60 * 60 * 1000
            RepeatInterval.WEEK -> totalDuration * 7 * 24 * 60 * 60 * 1000
            RepeatInterval.MONTH -> totalDuration * 30 * 24 * 60 * 60 * 1000
        }

        val repeatCount: Int = totalDurationMillis / intervalMillis

        val calendar = Calendar.getInstance()
        calendar.timeInMillis = startTime

        viewModelScope.launch {
            for (i in 0 until repeatCount) {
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

                ussdInterface.dialUssd(ussdCode, receiverPhone, transaction.id, time)

                when (intervalUnit) {
                    RepeatInterval.MINUTE -> calendar.add(Calendar.MINUTE, intervalValue)
                    RepeatInterval.HOUR -> calendar.add(Calendar.HOUR, intervalValue)
                    RepeatInterval.DAY -> calendar.add(Calendar.DAY_OF_MONTH, intervalValue)
                    RepeatInterval.WEEK -> calendar.add(Calendar.WEEK_OF_YEAR, intervalValue)
                    RepeatInterval.MONTH -> calendar.add(Calendar.MONTH, intervalValue)
                }
            }

            _rescheduleSuccess.value = true
            _snackbarMessage.value = "Offer rescheduled successfully"
        }
    }

    fun setRepeatCount(newValue: String) {
        _repeatCount.value = newValue.toInt()
    }

    fun setRepeatUnit(interval: RepeatInterval) {
        _repeatUnit.value = interval
    }

    fun resetSnackbar() {
        _snackbarMessage.value = null
    }
}