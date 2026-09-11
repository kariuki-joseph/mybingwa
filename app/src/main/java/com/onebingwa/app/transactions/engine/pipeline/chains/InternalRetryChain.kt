package com.onebingwa.app.transactions.engine.pipeline.chains

import com.onebingwa.app.transactions.engine.pipeline.handlers.InternalRetryHandler
import javax.inject.Inject

class InternalRetryChain @Inject constructor(
    internalRetryHandler: InternalRetryHandler
) : HandlerChain(
    sequentialHandlers = listOf(internalRetryHandler),
    parallelHandlers = emptyList()
)