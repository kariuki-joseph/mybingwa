package com.example.bingwahybrid.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bingwahybrid.domain.enums.TransactionStatus
import com.example.bingwahybrid.domain.model.Transaction
import com.example.bingwahybrid.domain.usecase.ObserveTransactionsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AutoRenewViewModel @Inject constructor(
    private val observeTransactionsUseCase: ObserveTransactionsUseCase,
) : ViewModel() {
    val transactions: StateFlow<List<Transaction>> = observeTransactionsUseCase.transactions
        .map { list ->
            list.filter { it.status == TransactionStatus.RESCHEDULED && it.rescheduleInfo == null }
        }
        .stateIn(
            viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    init {
        fetchScheduledTransactions()
    }

    private fun fetchScheduledTransactions() {
        viewModelScope.launch {
            observeTransactionsUseCase()
        }
    }
}