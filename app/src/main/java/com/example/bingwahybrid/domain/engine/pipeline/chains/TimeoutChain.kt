package com.example.bingwahybrid.domain.engine.pipeline.chains

import com.example.bingwahybrid.domain.engine.pipeline.handlers.AutoReplyHandler
import com.example.bingwahybrid.domain.engine.pipeline.handlers.RescheduleHandler
import com.example.bingwahybrid.domain.engine.pipeline.handlers.TimeoutHandler
import javax.inject.Inject

class TimeoutChain @Inject constructor(
    timeoutHandler: TimeoutHandler,
    rescheduleHandler: RescheduleHandler,
    autoReplyHandler: AutoReplyHandler
) : HandlerChain(
    sequentialHandlers = listOf(timeoutHandler),
    parallelHandlers = listOf(rescheduleHandler, autoReplyHandler)
)