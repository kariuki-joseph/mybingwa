package com.onebingwa.app.transactions.domain.usecases

import com.onebingwa.app.transactions.domain.model.Transaction
import com.onebingwa.app.transactions.domain.repository.TransactionRepository
import javax.inject.Inject

class GetTransactionsForPeriodUseCase @Inject constructor(
    private val transactionRepository: TransactionRepository
) {
    suspend operator fun invoke(startTime: Long, endTime: Long): List<Transaction> {
        return transactionRepository.getTransactionsBetween(startTime, endTime)
    }
}