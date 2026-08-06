package com.onebingwa.app.domain.engine.pipeline.chains

import com.onebingwa.app.domain.engine.pipeline.handlers.AutoReplyHandler
import com.onebingwa.app.domain.engine.pipeline.handlers.ExternalRetryHandler
import com.onebingwa.app.domain.engine.pipeline.handlers.TimeoutHandler
import javax.inject.Inject

class TimeoutChain @Inject constructor(
    timeoutHandler: TimeoutHandler,
    externalRetryHandler: ExternalRetryHandler,
    autoReplyHandler: AutoReplyHandler
) : HandlerChain(
    sequentialHandlers = listOf(timeoutHandler),
    parallelHandlers = listOf(externalRetryHandler, autoReplyHandler)
)