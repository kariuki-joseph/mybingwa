package com.onebingwa.app.transactions.domain.usecases

import com.onebingwa.app.transactions.domain.model.Transaction
import com.onebingwa.app.transactions.domain.repository.TransactionRepository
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