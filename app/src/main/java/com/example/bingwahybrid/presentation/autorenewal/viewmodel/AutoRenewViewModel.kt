package com.example.bingwahybrid.presentation.autorenewal.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bingwahybrid.domain.enums.LoadingState
import com.example.bingwahybrid.domain.model.Transaction
import com.example.bingwahybrid.domain.transactions.repository.TransactionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AutoRenewViewModel @Inject constructor(
    private val transactionRepository: TransactionRepository,
) : ViewModel() {

    private val _loadingState = MutableStateFlow<LoadingState>(LoadingState.Idle)
    val loadingState: StateFlow<LoadingState> = _loadingState

    private val _transactions = MutableStateFlow<List<Transaction>>(emptyList())
    val transactions: StateFlow<List<Transaction>> = _transactions

    init {
        viewModelScope.launch {
            _loadingState.value = LoadingState.Loading
            try {
                transactionRepository.getAutoRenewalParentTransactions()
                    .collect { transactionList ->
                        _transactions.value = transactionList
                        _loadingState.value = LoadingState.Success("Transactions loaded successfully")
                    }
            } catch (e: Exception) {
                _loadingState.value = LoadingState.Failure(e.message.toString())
            }
        }
    }
}