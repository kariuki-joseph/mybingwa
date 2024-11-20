package com.example.bingwahybrid.domain.usecase

import com.example.bingwahybrid.domain.repository.TransactionRepository
import java.util.UUID
import javax.inject.Inject

class DeleteTransactionUseCase @Inject constructor(
    private val transactionRepository: TransactionRepository,
) {
    suspend operator fun invoke(transactionId: UUID) {
         transactionRepository.deleteTransaction(transactionId)
    }
}