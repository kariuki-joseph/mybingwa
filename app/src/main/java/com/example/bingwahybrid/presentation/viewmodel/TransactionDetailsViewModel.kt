package com.example.bingwahybrid.presentation.viewmodel

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.work.WorkManager
import com.example.bingwahybrid.domain.enums.TransactionStatus
import com.example.bingwahybrid.domain.model.Transaction
import com.example.bingwahybrid.domain.usecase.DeleteTransactionUseCase
import com.example.bingwahybrid.domain.usecase.ObserveTransactionsUseCase
import com.example.bingwahybrid.domain.usecase.RetryTransactionUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

private const val TAG = "TransactionDetailsViewModel"

@HiltViewModel
class TransactionDetailsViewModel @Inject constructor(
    private val deleteTransactionUseCase: DeleteTransactionUseCase,
    observeTransactionsUseCase: ObserveTransactionsUseCase,
    private val retryTransactionUseCase: RetryTransactionUseCase,
    @ApplicationContext private val context: Context,
) : ViewModel() {
    private val transactions: Flow<List<Transaction>> = observeTransactionsUseCase()

    private val _transaction = MutableStateFlow<Transaction?>(null)
    val transaction: StateFlow<Transaction?> = _transaction.asStateFlow()

    val scheduledTransactions: StateFlow<List<Transaction>> =
        transactions.map { transactionsList ->
            transaction.value?.id?.let { parentId ->
                transactionsList
                    .filter { it.rescheduleInfo?.parentTransactionId == parentId }
                    .sortedBy { it.rescheduleInfo?.time }
            } ?: emptyList()
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    private val _onDeleteSuccess = MutableStateFlow(false)
    val onDeleteSuccess: StateFlow<Boolean> = _onDeleteSuccess.asStateFlow()

    private val _isRetrying = MutableStateFlow(false)
    val isRetrying: StateFlow<Boolean> = _isRetrying.asStateFlow()

    fun getTransaction(transactionId: UUID) {
        viewModelScope.launch {
            transactions.map { list -> list.find { it.id == transactionId } }
                .stateIn(viewModelScope, SharingStarted.Lazily, null) // Cache result
                .collect { _transaction.value = it }
        }
    }

    fun retryTransaction(transaction: Transaction) {
        if (transaction.offer == null) {
            _snackbarMessage.value = "Cannot retry. Offer is not available"
            return
        }

        viewModelScope.launch {
            try {
                _isRetrying.value = true
                retryTransactionUseCase(transaction)
                observeTransactionStatus(transaction.id) { success, responseMessage ->
                    _isRetrying.value = false
                    _snackbarMessage.value =
                        if (success) "Success: $responseMessage" else "Failed: $responseMessage"
                }
            } catch (e: Exception) {
                _snackbarMessage.value = e.message
                _isRetrying.value = false
            }
        }
    }

    private suspend fun observeTransactionStatus(
        transactionId: UUID,
        callback: (success: Boolean, response: String) -> Unit,
    ) {
        transactions.map { list -> list.firstOrNull { it.id == transactionId } }
            .stateIn(viewModelScope, SharingStarted.Lazily, null) // Cache transaction
            .collect { transaction ->
                transaction?.let {
                    Log.d(TAG, it.toString())
                    when (it.status) {
                        TransactionStatus.SUCCESS -> callback(true, it.responseMessage)
                        TransactionStatus.FAILED -> callback(false, it.responseMessage)
                        else -> {}
                    }
                }
            }
    }

    fun deleteTransaction() {
        viewModelScope.launch {
            try {
                _transaction.value?.let { transaction ->
                    deleteTransactionUseCase(transaction.id)
                    WorkManager.getInstance(context).cancelAllWorkByTag(transaction.id.toString())
                    _onDeleteSuccess.value = true
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error deleting transaction", e)
                _snackbarMessage.value = e.message
            }
        }
    }

    fun resetSnackbarMessage() {
        _snackbarMessage.value = null
    }
}