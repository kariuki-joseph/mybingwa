package com.example.bingwahybrid.domain.engine.pipeline.handlers

import com.example.bingwahybrid.domain.engine.pipeline.TransactionHandler
import com.example.bingwahybrid.domain.engine.pipeline.chains.HandlerChain
import com.example.bingwahybrid.domain.enums.TransactionStatus
import com.example.bingwahybrid.domain.model.TransactionContext
import com.example.bingwahybrid.domain.statistics.usecase.IncrementAgentCommissionUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AgentCommissionHandler @Inject constructor(
    private val incrementAgentCommissionUseCase: IncrementAgentCommissionUseCase,
) : TransactionHandler {
    override suspend fun handle(
        context: TransactionContext,
        chain: HandlerChain
    ): TransactionContext? {
        if (context.transaction.status != TransactionStatus.SUCCESS) return context
        withContext(Dispatchers.IO) {
            incrementAgentCommissionUseCase(context.transaction.offer)
        }

        return context
    }
}