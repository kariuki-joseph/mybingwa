package com.example.bingwahybrid.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bingwahybrid.domain.model.Transaction
import com.example.bingwahybrid.domain.model.Transaction.Companion.isAutoRenewalParentTransaction
import com.example.bingwahybrid.domain.usecase.ObserveTransactionsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class AutoRenewViewModel @Inject constructor(
    observeTransactionsUseCase: ObserveTransactionsUseCase,
) : ViewModel() {
    val transactions: StateFlow<List<Transaction>> = observeTransactionsUseCase()
        .map { sortedMap ->
            sortedMap.values.filter { it.isAutoRenewalParentTransaction() }
        }
        .stateIn(
            viewModelScope,
            started = SharingStarted.Lazily,
            initialValue = emptyList()
        )
}