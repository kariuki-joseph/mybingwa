package com.example.bingwahybrid.domain.engine.pipeline.handlers

import com.example.bingwahybrid.domain.engine.pipeline.TransactionHandler
import com.example.bingwahybrid.domain.engine.pipeline.chains.HandlerChain
import com.example.bingwahybrid.domain.engine.utils.isNonRetriableResponse
import com.example.bingwahybrid.domain.enums.TransactionStatus
import com.example.bingwahybrid.domain.enums.TransactionType
import com.example.bingwahybrid.domain.model.TransactionContext
import com.example.bingwahybrid.domain.sms.utils.isConnectionProblemResponse
import com.example.bingwahybrid.domain.transactions.usecases.RescheduleTransactionUseCase
import com.example.bingwahybrid.domain.transactions.usecases.UpdateTransactionUseCase
import com.example.bingwahybrid.domain.utils.getTimeAfterMinutes
import javax.inject.Inject

class ExternalRetryHandler @Inject constructor(
    private val rescheduleTransactionUseCase: RescheduleTransactionUseCase,
    private val updateTransactionUseCase: UpdateTransactionUseCase,
) : TransactionHandler {

    override suspend fun handle(
        context: TransactionContext,
        chain: HandlerChain
    ): TransactionContext {
        val transaction = context.transaction
        val offer = transaction.offer ?: return context

        if (transaction.type in setOf(
                TransactionType.AIRTIME_BALANCE_CHECK,
                TransactionType.SUBSCRIPTION_RENEWAL
            )
        ) return context

        if (isNonRetriableResponse(transaction.responseMessage)) {
            val updated = transaction.copy(status = TransactionStatus.FAILED)
            updateTransactionUseCase(updated)
            return context.copy(transaction = updated, stopPipeline = true)
        }

        if (transaction.externalRetries >= offer.numberOfRetries) {
            val failureReason = transaction.responseMessage.trim()
            val responseMessage = buildString {
                append("Failed after ${transaction.externalRetries} retries.")
                if (failureReason.isNotBlank()) {
                    append('\n')
                    append(failureReason)
                }
            }
            val updated = transaction.copy(
                status = TransactionStatus.FAILED,
                responseMessage = responseMessage,
            )
            updateTransactionUseCase(updated)
            return context.copy(transaction = updated, stopPipeline = true)
        }

        if (!offer.autoRetry) {
            val updated = transaction.copy(status = TransactionStatus.FAILED)
            updateTransactionUseCase(updated)
            return context.copy(transaction = updated, stopPipeline = true)
        }

        val incrementedTransaction = transaction.copy(externalRetries = transaction.externalRetries + 1)
        val retryTime = getTimeAfterMinutes(offer.retryIntervalMins)

        return when {
            isConnectionProblemResponse(transaction.responseMessage) && offer.autoRetryConnectionProblems -> {
                updateTransactionUseCase(transaction)
                val reason = "Rescheduled. Initial request failed due to connection problems"
                val rescheduled = rescheduleTransactionUseCase(
                    incrementedTransaction,
                    time = retryTime,
                    reason = reason,
                    incrementExternalRetries = false,
                )
                context.copy(
                    transaction = rescheduled,
                    stopPipeline = true,
                    shouldSendAutoReply = false
                )
            }

            else -> {
                updateTransactionUseCase(transaction)
                val rescheduled = rescheduleTransactionUseCase(
                    incrementedTransaction,
                    time = retryTime,
                    incrementExternalRetries = false,
                )
                context.copy(transaction = rescheduled, stopPipeline = true)
            }
        }
    }
}
