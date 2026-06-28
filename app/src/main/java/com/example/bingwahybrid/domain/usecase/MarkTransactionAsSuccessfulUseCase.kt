package com.example.bingwahybrid.domain.usecase

import android.content.Context
import androidx.work.WorkManager
import com.example.bingwahybrid.domain.engagebot.lifecycle.EngageBotSessionLifecycle
import com.example.bingwahybrid.domain.engine.pipeline.chains.PostProcessingChain
import com.example.bingwahybrid.domain.engine.pipeline.chains.SuccessChain
import com.example.bingwahybrid.domain.enums.TransactionStatus
import com.example.bingwahybrid.domain.model.Transaction
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

class MarkTransactionAsSuccessfulUseCase @Inject constructor(
    @ApplicationContext private val context: Context,
    private val successChain: SuccessChain,
    private val postProcessingChain: PostProcessingChain,
    private val engageBotSessionLifecycle: EngageBotSessionLifecycle,
) {
    suspend operator fun invoke(transaction: Transaction, responseMessage: String? = null) {
        if (transaction.status == TransactionStatus.SUCCESS) return
        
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

    private suspend fun cleanupTransactionWorkers(transaction: Transaction) {
        when (transaction.status) {
            TransactionStatus.RESCHEDULED -> {
                WorkManager.getInstance(context).cancelAllWorkByTag(transaction.id.toString())
            }

            TransactionStatus.ENGAGE_BOT_ACTIVE -> {
                engageBotSessionLifecycle.endSession(transaction.customer)
            }

            else -> {}
        }
    }
}
