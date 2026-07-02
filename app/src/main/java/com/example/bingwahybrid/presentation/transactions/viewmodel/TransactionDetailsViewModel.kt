package com.example.bingwahybrid.presentation.transactions.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bingwahybrid.domain.enums.DeleteState
import com.example.bingwahybrid.domain.enums.LoadingState
import com.example.bingwahybrid.domain.enums.isSuccessful
import com.example.bingwahybrid.domain.enums.isTerminal
import com.example.bingwahybrid.domain.model.Transaction
import com.example.bingwahybrid.domain.model.TransactionHistoryEntry
import com.example.bingwahybrid.domain.transactions.repository.TransactionRepository
import com.example.bingwahybrid.domain.transactions.usecases.DeleteTransactionUseCase
import com.example.bingwahybrid.domain.transactions.usecases.MarkTransactionAsSuccessfulUseCase
import com.example.bingwahybrid.domain.transactions.usecases.ObserveTransactionStatusUseCase
import com.example.bingwahybrid.domain.transactions.usecases.RetryTransactionUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import java.util.UUID
import javax.inject.Inject

private const val TAG = "TransactionDetailsViewModel"

@HiltViewModel
class TransactionDetailsViewModel @Inject constructor(
    private val deleteTransactionUseCase: DeleteTransactionUseCase,
    private val retryTransactionUseCase: RetryTransactionUseCase,
    private val markTransactionAsSuccessfulUseCase: MarkTransactionAsSuccessfulUseCase,
    private val observeTransactionStatusUseCase: ObserveTransactionStatusUseCase,
    private val transactionRepository: TransactionRepository,
) : ViewModel() {
    private var observeTransactionJob: Job? = null
    private var loadTransactionJob: Job? = null
    private var detailsUpdatesJob: Job? = null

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

    private val _isMarkingAsSuccessful = MutableStateFlow(false)
    val isMarkingAsSuccessful: StateFlow<Boolean> = _isMarkingAsSuccessful.asStateFlow()

    private val _topUpTransactions = MutableStateFlow<List<Transaction>>(emptyList())
    val topUpTransactions: StateFlow<List<Transaction>> = _topUpTransactions.asStateFlow()

    private val _transactionHistory = MutableStateFlow<List<TransactionHistoryEntry>>(emptyList())
    val transactionHistory: StateFlow<List<TransactionHistoryEntry>> = _transactionHistory.asStateFlow()

    private val _transactionLoadingState = MutableStateFlow<LoadingState>(LoadingState.Idle)
    val loadingState: StateFlow<LoadingState> = _transactionLoadingState

    private val _scheduledTransactionsLoadingState =
        MutableStateFlow<LoadingState>(LoadingState.Idle)
    val scheduledTransactionsLoadingState: StateFlow<LoadingState> =
        _scheduledTransactionsLoadingState

    fun getTransaction(transactionId: UUID) {
        loadTransactionJob?.cancel()
        detailsUpdatesJob?.cancel()
        loadTransactionJob = viewModelScope.launch {
            _transactionLoadingState.value = LoadingState.Loading
            _transaction.value = null
            _transactionHistory.value = emptyList()
            _topUpTransactions.value = emptyList()
            try {
                val (loaded, history, topUps) = withTimeout(TRANSACTION_LOAD_TIMEOUT_MS) {
                    coroutineScope {
                        val transactionDeferred = async {
                            transactionRepository.getTransactionByIdFlow(transactionId)
                                .catch { emit(null) }
                                .first()
                        }
                        val historyDeferred = async {
                            transactionRepository.getTransactionHistory(transactionId).first()
                        }
                        val topUpsDeferred = async {
                            transactionRepository.getTopUpTransactionsForParent(transactionId).first()
                        }
                        Triple(
                            transactionDeferred.await(),
                            historyDeferred.await(),
                            topUpsDeferred.await(),
                        )
                    }
                }
                if (loaded == null) {
                    _transactionLoadingState.value = LoadingState.Failure(TRANSACTION_NOT_FOUND_MESSAGE)
                    return@launch
                }
                _transaction.value = loaded
                _transactionHistory.value = history
                _topUpTransactions.value = topUps
                _transactionLoadingState.value = LoadingState.Success("Transaction loaded")

                detailsUpdatesJob = viewModelScope.launch {
                    launch {
                        transactionRepository.getTransactionByIdFlow(transactionId)
                            .drop(1)
                            .collectLatest { _transaction.value = it }
                    }
                    launch {
                        transactionRepository.getTopUpTransactionsForParent(transactionId)
                            .drop(1)
                            .collectLatest { _topUpTransactions.value = it }
                    }
                    launch {
                        transactionRepository.getTransactionHistory(transactionId)
                            .drop(1)
                            .collectLatest { _transactionHistory.value = it }
                    }
                }
            } catch (_: TimeoutCancellationException) {
                _transaction.value = null
                _transactionLoadingState.value = LoadingState.Failure(TRANSACTION_LOAD_TIMEOUT_MESSAGE)
            } catch (e: Exception) {
                Log.e(TAG, "Error loading transaction", e)
                _transaction.value = null
                _transactionLoadingState.value = LoadingState.Failure(TRANSACTION_LOAD_FAILED_MESSAGE)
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

    fun retryTransaction(transactionId: UUID) {
        viewModelScope.launch {
            observeTransactionJob?.cancel()
            try {
                _isRetrying.value = true
                val savedTransaction = transactionRepository.getTransactionById(transactionId)
                    ?: throw Exception("Transaction not found")

                observeTransactionJob = observeTransactionStatusUseCase(transactionId)
                    .onEach { (success, message) ->
                        _isRetrying.value = false
                        _snackbarMessage.value =
                            if (success) "Success: $message" else "Failed: $message"
                        observeTransactionJob?.cancel()
                    }.launchIn(viewModelScope)

                retryTransactionUseCase(savedTransaction)

                val updatedTransaction = transactionRepository.getTransactionById(transactionId)
                if (_isRetrying.value && updatedTransaction?.status?.isTerminal() == true) {
                    observeTransactionJob?.cancel()
                    _isRetrying.value = false
                    val succeeded = updatedTransaction.status.isSuccessful()
                    _snackbarMessage.value = if (succeeded) {
                        "Success: ${updatedTransaction.responseMessage}"
                    } else {
                        "Failed: ${updatedTransaction.responseMessage}"
                    }
                }
            } catch (e: Exception) {
                observeTransactionJob?.cancel()
                _snackbarMessage.value = e.message
                _isRetrying.value = false
            }
        }
    }

    fun markTransactionAsSuccessful(transactionId: UUID) {
        viewModelScope.launch {
            try {
                _isMarkingAsSuccessful.value = true
                val savedTransaction = transactionRepository.getTransactionById(transactionId)
                    ?: throw Exception("Transaction not found")
                markTransactionAsSuccessfulUseCase(savedTransaction)
                _snackbarMessage.value = "Transaction marked as successful"
            } catch (e: Exception) {
                Log.e(TAG, "Error marking transaction as successful", e)
                _snackbarMessage.value = e.message ?: "Failed to mark transaction as successful"
            } finally {
                _isMarkingAsSuccessful.value = false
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

    companion object {
        private const val TRANSACTION_LOAD_TIMEOUT_MS = 10_000L
        const val TRANSACTION_LOAD_TIMEOUT_MESSAGE =
            "This transaction could not be loaded. Please try again later."
        const val TRANSACTION_NOT_FOUND_MESSAGE =
            "This transaction is no longer available. It may have been deleted."
        const val TRANSACTION_LOAD_FAILED_MESSAGE =
            "Could not load this transaction. Please try again."
    }
}