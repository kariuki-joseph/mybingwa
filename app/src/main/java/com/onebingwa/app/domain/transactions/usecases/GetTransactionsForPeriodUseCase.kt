package com.onebingwa.app.domain.transactions.usecases

import com.onebingwa.app.domain.model.Transaction
import com.onebingwa.app.domain.transactions.repository.TransactionRepository
import javax.inject.Inject

class GetTransactionsForPeriodUseCase @Inject constructor(
    private val transactionRepository: TransactionRepository
) {
    suspend operator fun invoke(startTime: Long, endTime: Long): List<Transaction> {
        return transactionRepository.getTransactionsBetween(startTime, endTime)
    }
}