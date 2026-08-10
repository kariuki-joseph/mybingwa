package com.onebingwa.app.domain.engine.pipeline.handlers

import com.onebingwa.app.domain.engine.pipeline.TransactionHandler
import com.onebingwa.app.domain.engine.pipeline.chains.HandlerChain
import com.onebingwa.app.domain.enums.TransactionStatus
import com.onebingwa.app.domain.model.TransactionContext
import com.onebingwa.app.domain.statistics.usecase.IncrementAgentCommissionUseCase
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
        if (context.isDryRun || context.transaction.status != TransactionStatus.SUCCESS) return context
        withContext(Dispatchers.IO) {
            incrementAgentCommissionUseCase(context.transaction.offer)
        }

        return context
    }
}