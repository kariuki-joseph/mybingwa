package com.onebingwa.app.domain.transactions.usecases

import com.onebingwa.app.domain.model.Transaction
import com.onebingwa.app.domain.transactions.repository.TransactionRepository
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