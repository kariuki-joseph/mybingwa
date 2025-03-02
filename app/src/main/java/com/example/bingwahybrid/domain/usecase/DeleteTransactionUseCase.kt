package com.example.bingwahybrid.domain.usecase

import android.content.Context
import android.util.Log
import androidx.work.WorkManager
import com.example.bingwahybrid.domain.model.Transaction.Companion.isAutoRenewalParentTransaction
import com.example.bingwahybrid.domain.repository.TransactionRepository
import java.util.UUID
import javax.inject.Inject

private const val TAG = "DeleteTransactionUseCase"

class DeleteTransactionUseCase @Inject constructor(
    private val context: Context,
    private val transactionRepository: TransactionRepository,
) {
    suspend operator fun invoke(transactionId: UUID) {
        try {
            val transaction = transactionRepository.getTransactionById(transactionId)
                ?: throw Exception("Transaction seems to have already been deleted")

            when {
                transaction.isAutoRenewalParentTransaction() -> {
                    transactionRepository.getScheduledTransactionsForTransactionId(transactionId)
                        .collect { childTransactions ->
                            childTransactions.forEach { trans ->
                                transactionRepository.deleteTransaction(trans.id)
                                cancelScheduledTransactionWork(trans.id)
                            }
                        }

                    transactionRepository.deleteTransaction(transactionId)
                }

                else -> {
                    transactionRepository.deleteTransaction(transactionId)
                }
            }

            transactionRepository.transactionQueue.removeIf { it.id == transactionId }
            cancelScheduledTransactionWork(transactionId)

        } catch (e: Exception) {
            Log.e(TAG, e.message.toString())
            throw e
        }
    }

    private fun cancelScheduledTransactionWork(transactionId: UUID) {
        WorkManager.getInstance(context).cancelAllWorkByTag(transactionId.toString())
    }
}