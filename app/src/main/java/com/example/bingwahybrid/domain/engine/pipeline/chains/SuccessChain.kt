package com.example.bingwahybrid.domain.engine.pipeline.chains

import com.example.bingwahybrid.domain.engine.pipeline.handlers.AgentCommissionHandler
import com.example.bingwahybrid.domain.engine.pipeline.handlers.AutoReplyHandler
import com.example.bingwahybrid.domain.engine.pipeline.handlers.UpdateTransactionHandler
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SuccessChain @Inject constructor(
    updateTransactionHandler: UpdateTransactionHandler,
    autoReplyHandler: AutoReplyHandler,
    agentCommissionHandler: AgentCommissionHandler,
) : HandlerChain(
    sequentialHandlers = emptyList(),
    parallelHandlers = listOf(updateTransactionHandler, autoReplyHandler, agentCommissionHandler)
)