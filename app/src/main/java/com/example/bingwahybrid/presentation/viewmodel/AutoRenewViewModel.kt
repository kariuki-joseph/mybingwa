package com.example.bingwahybrid.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bingwahybrid.domain.enums.TransactionStatus
import com.example.bingwahybrid.domain.model.Transaction
import com.example.bingwahybrid.domain.usecase.ObserveTransactionsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AutoRenewViewModel @Inject constructor(
    private val observeTransactionsUseCase: ObserveTransactionsUseCase,
) : ViewModel() {
    private val _transactions = MutableStateFlow<List<Transaction>>(emptyList())
    val transactions: StateFlow<List<Transaction>> = _transactions

    init {
        fetchScheduledTransactions()
    }

    private fun fetchScheduledTransactions() {
        viewModelScope.launch {
            observeTransactionsUseCase().collect { transactions ->
                val filteredTransactions =
                    transactions.filter { it.status == TransactionStatus.RESCHEDULED && it.rescheduleInfo == null }
                _transactions.value = filteredTransactions
            }
        }
    }
}