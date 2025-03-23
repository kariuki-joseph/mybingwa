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
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

private const val TAG = "TransactionDetailsViewModel"

@HiltViewModel
class TransactionDetailsViewModel @Inject constructor(
    private val deleteTransactionUseCase: DeleteTransactionUseCase,
    private val retryTransactionUseCase: RetryTransactionUseCase,
    private val observeTransactionStatusUseCase: ObserveTransactionStatusUseCase,
    private val transactionRepository: TransactionRepository,
    private val sharedTransactionViewModel: SharedTransactionViewModel,
) : ViewModel() {
    private var observeTransactionJob: Job? = null

    private val _transaction = MutableStateFlow<Transaction?>(null)
    val transaction: StateFlow<Transaction?> = _transaction.asStateFlow()

    private val _scheduledTransactions = MutableStateFlow<List<Transaction>>(emptyList())
    val scheduledTransactions: StateFlow<List<Transaction>> = _scheduledTransactions.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    private val _deleteState = MutableStateFlow<DeleteState>(DeleteState.Idle)
    val deleteState: StateFlow<DeleteState> = _deleteState

    private val _isRetrying = MutableStateFlow(false)
    val isRetrying: StateFlow<Boolean> = _isRetrying.asStateFlow()

    private val _transactionLoadingState = MutableStateFlow<LoadingState>(LoadingState.Idle)
    val loadingState: StateFlow<LoadingState> = _transactionLoadingState

    private val _scheduledTransactionsLoadingState =
        MutableStateFlow<LoadingState>(LoadingState.Idle)
    val scheduledTransactionsLoadingState: StateFlow<LoadingState> =
        _scheduledTransactionsLoadingState

    fun getTransaction(transactionId: UUID) {
        viewModelScope.launch {
            transactionRepository.getTransactionByIdFlow(transactionId)
                .onStart { _transactionLoadingState.value = LoadingState.Loading }
                .catch { e ->
                    _transactionLoadingState.value =
                        LoadingState.Failure(e.message ?: "An unknown error occurred")
                }
                .stateIn(viewModelScope, SharingStarted.Lazily, null)
                .collectLatest {
                    _transaction.value = it
                    _transactionLoadingState.value =
                        if (it != null) LoadingState.Success("Transaction loaded") else LoadingState.Idle
                }
        }
    }

    fun getScheduledTransactionsForTransactionId(transactionId: UUID) {
        viewModelScope.launch {
            transactionRepository.getScheduledTransactionsForTransactionId(transactionId)
                .onStart { _scheduledTransactionsLoadingState.value = LoadingState.Loading }
                .catch { e ->
                    _scheduledTransactionsLoadingState.value =
                        LoadingState.Failure(e.message ?: "Unknown error loading transactions")
                }
                .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
                .collectLatest {
                    _scheduledTransactions.value = it
                    _scheduledTransactionsLoadingState.value =
                        if (it.isNotEmpty()) LoadingState.Success("Scheduled transactions loaded successfully") else LoadingState.Idle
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
                    sharedTransactionViewModel.setDeletedTransactionId(transaction.id)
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