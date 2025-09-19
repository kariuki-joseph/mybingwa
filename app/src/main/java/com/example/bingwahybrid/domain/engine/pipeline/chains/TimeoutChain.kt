package com.example.bingwahybrid.domain.engine.pipeline.chains

import com.example.bingwahybrid.domain.engine.pipeline.handlers.AutoReplyHandler
import com.example.bingwahybrid.domain.engine.pipeline.handlers.ExternalRetryHandler
import com.example.bingwahybrid.domain.engine.pipeline.handlers.TimeoutHandler
import javax.inject.Inject

class TimeoutChain @Inject constructor(
    timeoutHandler: TimeoutHandler,
    externalRetryHandler: ExternalRetryHandler,
    autoReplyHandler: AutoReplyHandler
) : HandlerChain(
    sequentialHandlers = listOf(timeoutHandler),
    parallelHandlers = listOf(externalRetryHandler, autoReplyHandler)
)