package com.onebingwa.app.domain.engine.pipeline.chains

import com.onebingwa.app.domain.engine.pipeline.handlers.AgentCommissionHandler
import com.onebingwa.app.domain.engine.pipeline.handlers.AutoReplyHandler
import com.onebingwa.app.domain.engine.pipeline.handlers.UpdateTransactionHandler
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