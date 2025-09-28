package com.example.bingwahybrid.domain.engine.pipeline.chains

import com.example.bingwahybrid.domain.engine.pipeline.handlers.AutoReplyHandler
import com.example.bingwahybrid.domain.engine.pipeline.handlers.ExternalRetryHandler
import javax.inject.Inject

class ExternalRetryChain @Inject constructor(
    externalRetryHandler: ExternalRetryHandler,
    autoReplyHandler: AutoReplyHandler
) : HandlerChain(
    sequentialHandlers = listOf(externalRetryHandler), // retry first
    parallelHandlers = listOf(autoReplyHandler) // auto-reply in parallel
)