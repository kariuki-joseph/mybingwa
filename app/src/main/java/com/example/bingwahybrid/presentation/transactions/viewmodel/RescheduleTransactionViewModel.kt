package com.example.bingwahybrid.presentation.transactions.viewmodel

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
import com.example.bingwahybrid.domain.transactions.usecases.GetTransactionUseCase
import com.example.bingwahybrid.domain.transactions.usecases.RescheduleTransactionUseCase
import com.example.bingwahybrid.domain.transactions.usecases.UpdateTransactionUseCase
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
class RescheduleTransactionViewModel @Inject constructor(
    private val dialUssdUseCase: DialUssdUseCase,
    private val getTransactionUseCase: GetTransactionUseCase,
    private val createTransactionUseCase: CreateTransactionUseCase,
    private val updateTransactionUseCase: UpdateTransactionUseCase,
    private val rescheduleTransactionUseCase: RescheduleTransactionUseCase,
    private val offerRepository: OfferRepository,
) : ViewModel() {
    val offers: StateFlow<List<Offer>> = offerRepository.offers.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000), emptyList()
    )

    private val _transaction: MutableStateFlow<Transaction?> = MutableStateFlow(null)
    val transaction: StateFlow<Transaction?> = _transaction.asStateFlow()

    private val _snackBarMessage = MutableStateFlow<String?>(null)
    val snackBarMessage: StateFlow<String?> = _snackBarMessage.asStateFlow()

    private val _rescheduleSuccess = MutableStateFlow(false)
    val rescheduleSuccess: StateFlow<Boolean> = _rescheduleSuccess.asStateFlow()
    private var renewCount = 0
    private var renewInterval = RenewInterval.DAY

    fun resetSnackBarMessage() {
        _snackBarMessage.value = null
    }

    fun onAutoRenew(renewCount: Int, interval: RenewInterval) {
        this.renewCount = renewCount
        this.renewInterval = interval
    }

    fun getTransaction(transactionId: String) {
        viewModelScope.launch {
            try {
                _transaction.value = getTransactionUseCase(UUID.fromString(transactionId))
            } catch (e: Exception) {
                _snackBarMessage.value = e.message
            }
        }
    }

    fun rescheduleTransaction(originalTransaction: Transaction?, newOffer: Offer?, time: Long) {
        val currentTime = System.currentTimeMillis()
        val diff = time - currentTime

        if (originalTransaction == null) {
            _snackBarMessage.value = "Original transaction not found. Please go back and try again"
            return
        }

        if (newOffer == null) {
            _snackBarMessage.value = "Please select an offer first"
            return
        }

        if (diff < 0) {
            _snackBarMessage.value = "You can only reschedule to a future date"
            return
        }

        val customer = originalTransaction.customer
        val isAutoRenew = renewCount != 0

        if (!isAutoRenew) {
            viewModelScope.launch {
                try {
                    rescheduleTransactionUseCase(
                        originalTransaction,
                        newOffer = newOffer,
                        time = time
                    )
                    _rescheduleSuccess.value = true
                    _snackBarMessage.value = "Offer rescheduled successfully"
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
                for (i in 0 until renewCount) {
                    val scheduledTransaction = Transaction(
                        id = UUID.randomUUID(),
                        amount = newOffer.price,
                        time = originalTransaction.time,
                        mpesaMessage = originalTransaction.mpesaMessage,
                        responseMessage = "",
                        status = TransactionStatus.SCHEDULED,
                        customer = customer,
                        offer = newOffer,
                        rescheduleInfo = RescheduleInfo(
                            parentTransactionId = originalTransaction.id,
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

                updateTransactionUseCase(
                    originalTransaction.copy(
                        status = TransactionStatus.RESCHEDULED
                    ),
                )
                _rescheduleSuccess.value = true
                _snackBarMessage.value = "Offer rescheduled successfully"
            } catch (e: Exception) {
                _rescheduleSuccess.value = false
                _snackBarMessage.value = e.message
            }
        }
    }


}