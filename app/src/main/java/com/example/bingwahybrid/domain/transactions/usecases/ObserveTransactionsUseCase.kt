package com.example.bingwahybrid.domain.transactions.usecases

import com.example.bingwahybrid.domain.model.Transaction
import com.example.bingwahybrid.domain.transactions.repository.TransactionRepository
import kotlinx.coroutines.flow.StateFlow
import java.util.SortedMap
import javax.inject.Inject

class ObserveTransactionsUseCase @Inject constructor(
    private val transactionRepository: TransactionRepository,
) {
    operator fun invoke(): StateFlow<SortedMap<Long, Transaction>> {
        transactionRepository.refreshTransactions()
        return transactionRepository.transactions
    }

}