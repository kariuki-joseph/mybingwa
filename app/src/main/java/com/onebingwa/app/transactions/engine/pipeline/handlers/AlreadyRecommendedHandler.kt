package com.onebingwa.app.transactions.engine.pipeline.handlers

import com.onebingwa.app.transactions.engine.pipeline.TransactionHandler
import com.onebingwa.app.transactions.engine.pipeline.chains.HandlerChain
import com.onebingwa.app.domain.enums.TransactionStatus
import com.onebingwa.app.transactions.domain.model.TransactionContext
import com.onebingwa.app.engagebot.domain.usecase.StartEngageBotForTransactionUseCase
import com.onebingwa.app.transactions.domain.usecases.UpdateTransactionUseCase
import javax.inject.Inject

class AlreadyRecommendedHandler @Inject constructor(
    private val updateTransactionUseCase: UpdateTransactionUseCase,
    private val startEngageBotForTransactionUseCase: StartEngageBotForTransactionUseCase
): TransactionHandler {
    override suspend fun handle(
        context: TransactionContext,
        chain: HandlerChain
    ): TransactionContext {
        if (context.isDryRun) {
            return context.copy(stopPipeline = true)
        }

        val transaction = context.transaction
        if (transaction.offer == null) return context

        val engageBotActivated = startEngageBotForTransactionUseCase(transaction)
        if (engageBotActivated) {
            val updatedTransaction = transaction.copy(
                status = TransactionStatus.ENGAGE_BOT_ACTIVE,
                responseMessage = "EngageBot activated. Customer has already been recommended this offer today",
            )
            updateTransactionUseCase(updatedTransaction)
            return context.copy(
                transaction = updatedTransaction,
                stopPipeline = true
            )
        }
        
        updateTransactionUseCase(transaction)
        return context.copy(stopPipeline = true)
    }
}