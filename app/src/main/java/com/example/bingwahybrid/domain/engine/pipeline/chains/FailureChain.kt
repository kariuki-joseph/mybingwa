package com.example.bingwahybrid.domain.engine.pipeline.chains

import com.example.bingwahybrid.domain.engine.pipeline.handlers.AutoReplyHandler
import com.example.bingwahybrid.domain.engine.pipeline.handlers.ExternalRetryHandler
import com.example.bingwahybrid.domain.engine.pipeline.handlers.UpdateTransactionHandler
import javax.inject.Inject

class FailureChain @Inject constructor(
    updateTransactionHandler: UpdateTransactionHandler,
    externalRetryHandler: ExternalRetryHandler,
    autoReplyHandler: AutoReplyHandler,
) : HandlerChain(
    sequentialHandlers = listOf(updateTransactionHandler, externalRetryHandler),
    parallelHandlers = listOf(autoReplyHandler)
)