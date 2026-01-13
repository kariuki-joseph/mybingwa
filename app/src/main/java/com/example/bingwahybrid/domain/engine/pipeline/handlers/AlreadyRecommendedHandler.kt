package com.example.bingwahybrid.domain.engine.pipeline.handlers

import com.example.bingwahybrid.domain.engine.pipeline.TransactionHandler
import com.example.bingwahybrid.domain.engine.pipeline.chains.HandlerChain
import com.example.bingwahybrid.domain.enums.TransactionStatus
import com.example.bingwahybrid.domain.model.TransactionContext
import com.example.bingwahybrid.domain.usecase.RescheduleTransactionUseCase
import com.example.bingwahybrid.domain.engagebot.usecase.StartEngageBotForTransactionUseCase
import com.example.bingwahybrid.domain.usecase.UpdateTransactionUseCase
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import javax.inject.Inject

class AlreadyRecommendedHandler @Inject constructor(
    private val rescheduleTransactionUseCase: RescheduleTransactionUseCase,
    private val updateTransactionUseCase: UpdateTransactionUseCase,
    private val startEngageBotForTransactionUseCase: StartEngageBotForTransactionUseCase
): TransactionHandler {
    override suspend fun handle(
        context: TransactionContext,
        chain: HandlerChain
    ): TransactionContext? {
        val transaction = context.transaction
        val offer = transaction.offer ?: return context

        val engageBotActivated = startEngageBotForTransactionUseCase(transaction)
        if (engageBotActivated) {
            val updatedTransaction = transaction.copy(
                status = TransactionStatus.ENGAGE_BOT_ACTIVE,
                responseMessage = "EngageBot activated. Customer has already been recommended this offer today"
            )
            updateTransactionUseCase(updatedTransaction)
            return context.copy(
                transaction = updatedTransaction,
                stopPipeline = true
            )
        }
        
        if (!offer.autoReschedule) {
            updateTransactionUseCase(transaction)
            return context.copy(stopPipeline = true)
        }

        val time = LocalTime.parse(
            offer.autoRescheduleRunTime,
            DateTimeFormatter.ofPattern("HH:mm")
        )

        val rescheduleDateTime = LocalDateTime.of(LocalDate.now().plusDays(1), time)
        val rescheduleMillis =
            rescheduleDateTime.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()

        val rescheduled = rescheduleTransactionUseCase(
            transaction,
            time = rescheduleMillis,
            reason = "Rescheduled. Customer has already been recommended this offer today",
            incrementExternalRetries = false
        )

        return context.copy(
            transaction = rescheduled,
            stopPipeline = true
        )
    }
}