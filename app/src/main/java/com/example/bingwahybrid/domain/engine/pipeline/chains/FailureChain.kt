package com.example.bingwahybrid.domain.engine.pipeline.chains

import com.example.bingwahybrid.domain.engine.pipeline.handlers.AutoReplyHandler
import com.example.bingwahybrid.domain.engine.pipeline.handlers.UpdateTransactionHandler
import javax.inject.Inject

class FailureChain @Inject constructor(
    updateTransactionHandler: UpdateTransactionHandler,
    autoReplyHandler: AutoReplyHandler,
    ) : HandlerChain(
    sequentialHandlers = emptyList(),
    parallelHandlers = listOf(updateTransactionHandler, autoReplyHandler)
)