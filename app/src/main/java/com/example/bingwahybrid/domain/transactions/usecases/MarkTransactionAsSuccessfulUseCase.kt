package com.example.bingwahybrid.domain.transactions.usecases

import android.content.Context
import androidx.work.WorkManager
import com.example.bingwahybrid.domain.engagebot.lifecycle.EngageBotSessionLifecycle
import com.example.bingwahybrid.domain.engine.pipeline.chains.PostProcessingChain
import com.example.bingwahybrid.domain.engine.pipeline.chains.SuccessChain
import com.example.bingwahybrid.domain.enums.TransactionStatus
import com.example.bingwahybrid.domain.model.Transaction
import com.example.bingwahybrid.domain.transactions.repository.OngoingTransactionsRepository
import com.example.bingwahybrid.domain.transactions.repository.TransactionRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.UUID
import javax.inject.Inject

class MarkTransactionAsSuccessfulUseCase @Inject constructor(
    @ApplicationContext private val context: Context,
    private val transactionRepository: TransactionRepository,
    private val ongoingTransactionsRepository: OngoingTransactionsRepository,
    private val successChain: SuccessChain,
    private val postProcessingChain: PostProcessingChain,
    private val engageBotSessionLifecycle: EngageBotSessionLifecycle,
) {
    suspend operator fun invoke(transaction: Transaction, responseMessage: String? = null) {
        if (transaction.status == TransactionStatus.SUCCESS) return

        clearInFlightProcessing(transaction.id)

        val updatedTransaction = transaction.copy(
            status = TransactionStatus.SUCCESS,
            responseMessage = responseMessage?.trim()?.takeIf { it.isNotEmpty() }
                ?: buildManualSuccessResponse(transaction),
        )

        try {
            successChain.proceed(updatedTransaction)
        } finally {
            cleanupTransactionWorkers(transaction)
            postProcessingChain.proceed(transaction)
        }
    }

    private fun buildManualSuccessResponse(transaction: Transaction): String =
        buildString {
            val previousResponse = transaction.responseMessage.trim()
            if (previousResponse.isNotEmpty()) {
                append(previousResponse)
                append('\n')
            }
            append("Transaction manually marked as successful")
        }

    private fun clearInFlightProcessing(transactionId: UUID) {
        ongoingTransactionsRepository.remove(transactionId)
        cancelScheduledTransactionWork(transactionId)
    }

    private fun cancelScheduledTransactionWork(transactionId: UUID) {
        WorkManager.getInstance(context).cancelAllWorkByTag(transactionId.toString())
    }

    private suspend fun cleanupTransactionWorkers(transaction: Transaction) {
        if (transaction.status == TransactionStatus.ENGAGE_BOT_ACTIVE) {
            engageBotSessionLifecycle.endSession(transaction.customer)
        }
    }
}
