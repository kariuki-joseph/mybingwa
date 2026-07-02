package com.example.bingwahybrid.domain.transactions.usecases

import android.content.Context
import android.util.Log
import androidx.work.WorkManager
import com.example.bingwahybrid.domain.transactions.engine.DialUssdUseCase
import com.example.bingwahybrid.domain.enums.TransactionStatus
import com.example.bingwahybrid.domain.model.Transaction
import com.example.bingwahybrid.domain.transactions.repository.OngoingTransactionsRepository
import com.example.bingwahybrid.domain.transactions.repository.TransactionRepository
import java.util.UUID
import javax.inject.Inject

private const val TAG = "RetryTransactionUseCase"

class RetryTransactionUseCase @Inject constructor(
    private val updateTransactionUseCase: UpdateTransactionUseCase,
    private val dialUssdUseCase: DialUssdUseCase,
    private val transactionRepository: TransactionRepository,
    private val ongoingTransactionsRepository: OngoingTransactionsRepository,
    private val context: Context,
) {
    suspend operator fun invoke(transaction: Transaction) {
        try {
            if (transaction.offer == null) {
                throw Exception("Offer is empty. Could not retry transaction")
            }

            ongoingTransactionsRepository.remove(transaction.id)
            val updatedTransaction = transaction.copy(
                status = TransactionStatus.SCHEDULED,
                internalRetries = 0,
                externalRetries = 0
            )

            updateTransactionUseCase(updatedTransaction, persistResponse = false)
            cancelScheduledTransactionWork(transaction.id)
            dialUssdUseCase(updatedTransaction)
        } catch (e: Exception) {
            Log.e(TAG, e.message.toString())
            throw e
        }
    }

    private fun cancelScheduledTransactionWork(transactionId: UUID) {
        WorkManager.getInstance(context).cancelAllWorkByTag(transactionId.toString())
    }
}