package com.example.bingwahybrid.domain.usecase

import com.example.bingwahybrid.domain.model.Transaction
import com.example.bingwahybrid.domain.repository.TransactionRepository
import javax.inject.Inject

class CreateScheduledTransactionUseCase @Inject constructor(
    private val transactionRepository: TransactionRepository,
) {
    suspend operator fun invoke(
        originalTransaction: Transaction,
        scheduledTransaction: Transaction,
    ) {
        transactionRepository.createScheduledTransaction(originalTransaction, scheduledTransaction)
    }
}