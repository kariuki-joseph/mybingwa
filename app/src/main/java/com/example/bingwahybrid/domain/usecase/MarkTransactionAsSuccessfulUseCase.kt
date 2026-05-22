package com.example.bingwahybrid.domain.usecase

import android.content.Context
import android.util.Log
import androidx.work.WorkManager
import com.example.bingwahybrid.domain.engagebot.lifecycle.EngageBotSessionLifecycle
import com.example.bingwahybrid.domain.engine.pipeline.chains.PostProcessingChain
import com.example.bingwahybrid.domain.engine.pipeline.chains.SuccessChain
import com.example.bingwahybrid.domain.enums.TransactionStatus
import com.example.bingwahybrid.domain.model.Transaction
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

private const val TAG = "MarkTransactionAsSuccessfulUseCase"

class MarkTransactionAsSuccessfulUseCase @Inject constructor(
    @ApplicationContext private val context: Context,
    private val successChain: SuccessChain,
    private val postProcessingChain: PostProcessingChain,
    private val engageBotSessionLifecycle: EngageBotSessionLifecycle,
) {
    suspend operator fun invoke(transaction: Transaction) {
        if (transaction.status == TransactionStatus.SUCCESS) {
            throw IllegalStateException("Transaction is already successful")
        }

        val previousResponse = transaction.responseMessage.trim()
        val responseMessage = buildString {
            if (previousResponse.isNotEmpty()) {
                append(previousResponse)
                append('\n')
            }
            append("Transaction manually marked as successful")
        }

        val updatedTransaction = transaction.copy(
            status = TransactionStatus.SUCCESS,
            responseMessage = responseMessage,
        )

        try {
            successChain.proceed(updatedTransaction)
        } catch (e: Exception) {
            Log.e(TAG, "Success chain failed", e)
            throw e
        } finally {
            cleanupTransactionWorkers(transaction)
            postProcessingChain.proceed(transaction)
        }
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
