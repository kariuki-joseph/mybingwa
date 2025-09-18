package com.example.bingwahybrid.domain.engine.pipeline.chains

import com.example.bingwahybrid.domain.engine.pipeline.handlers.AutoReplyHandler
import com.example.bingwahybrid.domain.engine.pipeline.handlers.RescheduleHandler
import com.example.bingwahybrid.domain.engine.pipeline.handlers.ResetRetriesHandler
import com.example.bingwahybrid.domain.engine.pipeline.handlers.UpdateTransactionHandler
import javax.inject.Inject

class FailureChain @Inject constructor(
    updateTransactionHandler: UpdateTransactionHandler,
    rescheduleHandler: RescheduleHandler,
    autoReplyHandler: AutoReplyHandler,
    resetRetriesHandler: ResetRetriesHandler,
) : HandlerChain(
    sequentialHandlers = listOf(updateTransactionHandler, rescheduleHandler),
    parallelHandlers = listOf(autoReplyHandler, resetRetriesHandler)
)