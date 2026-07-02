package com.example.bingwahybrid.domain.transactions.usecases

import android.content.Context
import android.util.Log
import androidx.work.WorkManager
import com.example.bingwahybrid.domain.model.Transaction
import com.example.bingwahybrid.domain.model.Transaction.Companion.isAutoRenewalParentTransaction
import com.example.bingwahybrid.domain.transactions.repository.OngoingTransactionsRepository
import com.example.bingwahybrid.domain.transactions.repository.TransactionRepository
import com.example.bingwahybrid.domain.portal.TransactionRelay
import com.example.bingwahybrid.domain.portal.events.TransactionEvent
import com.example.bingwahybrid.infrastructure.engagebot.workers.managers.EngageBotTimeoutWorkManager
import kotlinx.coroutines.flow.first
import java.util.UUID
import javax.inject.Inject

private const val TAG = "DeleteTransactionUseCase"

class DeleteTransactionUseCase @Inject constructor(
    private val context: Context,
    private val transactionRepository: TransactionRepository,
    private val ongoingTransactionsRepository: OngoingTransactionsRepository,
    private val transactionRelay: TransactionRelay
) {
    suspend operator fun invoke(transactionId: UUID, softDelete: Boolean = true) {
        try {
            val transaction = transactionRepository.getTransactionById(transactionId)
                ?: throw Exception("Transaction seems to have already been deleted")

            when {
                transaction.isAutoRenewalParentTransaction() -> {
                    val childTransactions: List<Transaction> =
                        transactionRepository.getScheduledTransactionsForTransactionId(transactionId)
                            .first()

                    childTransactions.forEach { trans ->
                        transactionRepository.deleteTransaction(trans.id, softDelete = false)
                        cancelScheduledTransactionWork(trans.id)
                        EngageBotTimeoutWorkManager.cancelTimeoutWorker(context, trans.id)
                    }
                }
            }

            transactionRepository.deleteTransaction(transactionId, softDelete)
            ongoingTransactionsRepository.remove(transactionId)
            cancelScheduledTransactionWork(transactionId)
            EngageBotTimeoutWorkManager.cancelTimeoutWorker(context, transactionId)

            val deleteEvent = TransactionEvent.Deleted(transactionId)
            transactionRelay.send(deleteEvent)

        } catch (e: Exception) {
            Log.e(TAG, e.message.toString())
            throw e
        }
    }

    private fun cancelScheduledTransactionWork(transactionId: UUID) {
        WorkManager.getInstance(context).cancelAllWorkByTag(transactionId.toString())
    }
}