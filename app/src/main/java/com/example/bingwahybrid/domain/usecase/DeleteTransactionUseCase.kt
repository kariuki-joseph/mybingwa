package com.example.bingwahybrid.domain.usecase

import android.content.Context
import android.util.Log
import androidx.work.WorkManager
import com.example.bingwahybrid.domain.enums.TransactionStatus
import com.example.bingwahybrid.domain.model.Transaction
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

            transactionRepository.transactionQueue.removeIf { it.id == transactionId }
            
            when {
                isParentTransaction(transaction) -> {
                    val childTransactions =
                        transactionRepository.getScheduledTransactionsForTransactionId(transactionId)
                    transactionRepository.deleteTransaction(transactionId)

                    childTransactions.forEach { trans ->
                        transactionRepository.deleteTransaction(trans.id)
                        WorkManager.getInstance(context).cancelAllWorkByTag(trans.id.toString())
                    }
                }

                else -> {
                    transactionRepository.deleteTransaction(transactionId)
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, e.message.toString())
            throw e
        }
    }

    private fun isParentTransaction(transaction: Transaction): Boolean {
        return transaction.status == TransactionStatus.RESCHEDULED && transaction.rescheduleInfo == null
    }
}