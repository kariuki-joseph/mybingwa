package com.example.bingwahybrid.domain.usecase

import android.util.Log
import com.example.bingwahybrid.domain.enums.TransactionStatus
import com.example.bingwahybrid.domain.model.Transaction
import com.example.bingwahybrid.domain.repository.TransactionRepository
import javax.inject.Inject

private const val TAG = "RetryTransactionUseCase"

class RetryTransactionUseCase @Inject constructor(
    private val updateTransactionUseCase: UpdateTransactionUseCase,
    private val dialUssdUseCase: DialUssdUseCase,
    private val transactionRepository: TransactionRepository,
) {
    suspend operator fun invoke(transaction: Transaction) {
        try {
            if (transaction.offer == null) {
                throw Exception("Offer is empty. Could not retry transaction")
            }

            transactionRepository.ongoingTransactions.remove(transaction.id)
            transactionRepository.transactionQueue.remove(transaction)
            val updatedTransaction = transaction.copy(status = TransactionStatus.SCHEDULED)
            updateTransactionUseCase(updatedTransaction)
            dialUssdUseCase(updatedTransaction)
        } catch (e: Exception) {
            Log.e(TAG, e.message.toString())
            throw e
        }
    }
}