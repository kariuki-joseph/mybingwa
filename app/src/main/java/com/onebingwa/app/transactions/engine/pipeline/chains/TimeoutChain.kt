package com.onebingwa.app.transactions.engine.pipeline.chains

import com.onebingwa.app.transactions.engine.pipeline.handlers.ExternalRetryHandler
import com.onebingwa.app.transactions.engine.pipeline.handlers.TimeoutHandler
import javax.inject.Inject

class TimeoutChain @Inject constructor(
    timeoutHandler: TimeoutHandler,
    externalRetryHandler: ExternalRetryHandler,
) : HandlerChain(
    sequentialHandlers = listOf(timeoutHandler),
    parallelHandlers = listOf(externalRetryHandler)
)
