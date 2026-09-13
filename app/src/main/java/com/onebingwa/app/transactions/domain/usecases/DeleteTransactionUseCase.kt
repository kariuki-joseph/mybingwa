package com.onebingwa.app.transactions.domain.usecases

import android.content.Context
import android.util.Log
import androidx.work.WorkManager
import com.onebingwa.app.transactions.domain.repository.OngoingTransactionsRepository
import com.onebingwa.app.transactions.domain.repository.TransactionRepository
import com.onebingwa.app.engagebot.infrastructure.workers.managers.EngageBotTimeoutWorkManager
import java.util.UUID
import javax.inject.Inject

private const val TAG = "DeleteTransactionUseCase"

class DeleteTransactionUseCase @Inject constructor(
    private val context: Context,
    private val transactionRepository: TransactionRepository,
    private val ongoingTransactionsRepository: OngoingTransactionsRepository,
) {
    suspend operator fun invoke(transactionId: UUID, softDelete: Boolean = true) {
        try {
            transactionRepository.getTransactionById(transactionId)
                ?: throw Exception("Transaction seems to have already been deleted")

            transactionRepository.deleteTransaction(transactionId, softDelete)
            ongoingTransactionsRepository.remove(transactionId)
            cancelScheduledTransactionWork(transactionId)
            EngageBotTimeoutWorkManager.cancelTimeoutWorker(context, transactionId)
        } catch (e: Exception) {
            Log.e(TAG, e.message.toString())
            throw e
        }
    }

    private fun cancelScheduledTransactionWork(transactionId: UUID) {
        WorkManager.getInstance(context).cancelAllWorkByTag(transactionId.toString())
    }
}
