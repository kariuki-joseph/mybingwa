package com.example.bingwahybrid.domain.usecase

import com.example.bingwahybrid.domain.model.Transaction
import com.example.bingwahybrid.domain.repository.TransactionRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

class ObserveTransactionsUseCase @Inject constructor(
    transactionRepository: TransactionRepository,
    applicationScope: CoroutineScope,
) {
    private val cachedTransactions = transactionRepository.transactions
        .stateIn(
            applicationScope,  // Keep active across ViewModels
            SharingStarted.Eagerly, // Always start collecting immediately
            emptyList() // Initial value
        )

    operator fun invoke(): StateFlow<List<Transaction>> = cachedTransactions
}