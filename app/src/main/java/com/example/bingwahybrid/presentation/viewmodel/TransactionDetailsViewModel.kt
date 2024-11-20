package com.example.bingwahybrid.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bingwahybrid.domain.model.Transaction
import com.example.bingwahybrid.domain.usecase.DeleteTransactionUseCase
import com.example.bingwahybrid.domain.usecase.DialUssdUseCase
import com.example.bingwahybrid.domain.usecase.FormatUssdUseCase
import com.example.bingwahybrid.domain.usecase.GetScheduledTransactionsUseCase
import com.example.bingwahybrid.domain.usecase.GetTransactionUseCase
import com.example.bingwahybrid.presentation.dto.TransactionDTO
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class TransactionDetailsViewModel @Inject constructor(
    private val formatUssdUseCase: FormatUssdUseCase,
    private val dialUssdUseCase: DialUssdUseCase,
    private val deleteTransactionUseCase: DeleteTransactionUseCase,
    private val getTransactionUseCase: GetTransactionUseCase,
    private val getScheduledTransactionsUseCase: GetScheduledTransactionsUseCase,
) : ViewModel() {

    private val _transactionDetails = MutableStateFlow<TransactionDTO?>(null)
    val transactionDetails: StateFlow<TransactionDTO?> = _transactionDetails.asStateFlow()

    private val _scheduledTransactions = MutableStateFlow<List<Transaction>>(emptyList())
    val scheduledTransactions: StateFlow<List<Transaction>> = _scheduledTransactions.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    private val _onDeleteSuccess = MutableStateFlow(false)
    val onDeleteSuccess: StateFlow<Boolean> = _onDeleteSuccess.asStateFlow()

    fun loadTransactionDetails(transactionId: UUID) {
        viewModelScope.launch {
            val transaction = getTransactionUseCase(transactionId)

            _transactionDetails.value = TransactionDTO(
                transaction = transaction,
                customer = transaction.customer,
                offer = transaction.offer
            )

            if (transaction.isRescheduled) {
                _scheduledTransactions.value = getScheduledTransactionsUseCase(transaction.id)
            }
        }
    }

    fun retryOffer() {
        viewModelScope.launch {
            _transactionDetails.value?.let {
                if (it.offer == null) {
                    _snackbarMessage.value = "Cannot retry. Offer is not available"
                    return@launch
                }
                val ussdCode = formatUssdUseCase(it.offer.ussdCode, it.customer.phone)
                dialUssdUseCase(ussdCode, it.transaction.id.toString())
            }
        }
    }

    fun deleteTransaction() {
        viewModelScope.launch {
            _transactionDetails.value?.let {
                deleteTransactionUseCase(it.transaction.id)
                _onDeleteSuccess.value = true
            }
        }
    }

    fun resetSnackbarMessage() {
        _snackbarMessage.value = null
    }
}