package com.example.bingwahybrid.presentation.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bingwahybrid.domain.enums.DeleteState
import com.example.bingwahybrid.domain.enums.LoadingState
import com.example.bingwahybrid.domain.model.Transaction
import com.example.bingwahybrid.domain.repository.TransactionRepository
import com.example.bingwahybrid.domain.usecase.DeleteTransactionUseCase
import com.example.bingwahybrid.domain.usecase.ObserveTransactionStatusUseCase
import com.example.bingwahybrid.domain.usecase.ObserveTransactionsUseCase
import com.example.bingwahybrid.domain.usecase.RetryTransactionUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.SortedMap
import java.util.UUID
import javax.inject.Inject

private const val TAG = "TransactionDetailsViewModel"

@HiltViewModel
class TransactionDetailsViewModel @Inject constructor(
    private val deleteTransactionUseCase: DeleteTransactionUseCase,
    observeTransactionsUseCase: ObserveTransactionsUseCase,
    private val retryTransactionUseCase: RetryTransactionUseCase,
    private val observeTransactionStatusUseCase: ObserveTransactionStatusUseCase,
    private val transactionRepository: TransactionRepository,
) : ViewModel() {
    private var observeTransactionJob: Job? = null
    private val transactions: StateFlow<SortedMap<Long, Transaction>> = observeTransactionsUseCase()

    private val _transaction = MutableStateFlow<Transaction?>(null)
    val transaction: StateFlow<Transaction?> = _transaction.asStateFlow()

    val scheduledTransactions: StateFlow<List<Transaction>> =
        transactions.map { sortedMap ->
            transaction.value?.id?.let { parentId ->
                sortedMap.values.filter { it.rescheduleInfo?.parentTransactionId == parentId }
                    .sortedBy { it.rescheduleInfo?.time }
            } ?: emptyList()
        }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    private val _deleteState = MutableStateFlow<DeleteState>(DeleteState.Idle)
    val deleteState: StateFlow<DeleteState> = _deleteState

    private val _isRetrying = MutableStateFlow(false)
    val isRetrying: StateFlow<Boolean> = _isRetrying.asStateFlow()

    private val _loadingState = MutableStateFlow<LoadingState>(LoadingState.Idle)
    val loadingState: StateFlow<LoadingState> = _loadingState

    fun getTransaction(transactionId: UUID) {
        viewModelScope.launch {
            transactionRepository.getTransactionByIdFlow(transactionId)
                .onStart { _loadingState.value = LoadingState.Loading }
                .catch { e ->
                    _loadingState.value =
                        LoadingState.Failure(e.message ?: "An unknown error occurred")
                }
                .stateIn(viewModelScope, SharingStarted.Lazily, null)
                .collectLatest {
                    _transaction.value = it
                    _loadingState.value =
                        if (it != null) LoadingState.Success("Transaction loaded") else LoadingState.Idle
                }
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

                // Start observing transaction status by collecting the flow
                observeTransactionJob?.cancel()
                observeTransactionJob = observeTransactionStatusUseCase(transaction.id)
                    .onEach { (success, message) ->
                        _isRetrying.value = false
                        _snackbarMessage.value =
                            if (success) "Success: $message" else "Failed: $message"

                        observeTransactionJob?.cancel()
                    }.launchIn(viewModelScope)

            } catch (e: Exception) {
                _snackbarMessage.value = e.message
                _isRetrying.value = false
            }
        }
    }

    fun deleteTransaction() {
        viewModelScope.launch {
            try {
                _transaction.value?.let { transaction ->
                    _deleteState.value = DeleteState.Deleting
                    deleteTransactionUseCase(transaction.id)
                    _deleteState.value = DeleteState.Deleted
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error deleting transaction", e)
                _snackbarMessage.value = e.message
                _deleteState.value = DeleteState.Failed(e.message ?: "Unknown error")
            }
        }
    }

    fun resetSnackbarMessage() {
        _snackbarMessage.value = null
    }
}