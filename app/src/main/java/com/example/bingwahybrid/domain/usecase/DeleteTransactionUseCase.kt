package com.example.bingwahybrid.domain.usecase

import com.example.bingwahybrid.domain.repository.TransactionRepository
import java.util.UUID
import javax.inject.Inject

class DeleteTransactionUseCase @Inject constructor(
    private val transactionRepository: TransactionRepository,
) {
    suspend operator fun invoke(transactionId: Any) {
        when (transactionId) {
            is UUID -> transactionRepository.deleteTransaction(transactionId)
            is Long -> transactionRepository.deleteScheduledTransaction(transactionId)
            else -> throw IllegalArgumentException("Invalid type for TransactionID")
        }
    }
}