package com.onebingwa.app.transactions.engine.pipeline.chains

import com.onebingwa.app.transactions.engine.pipeline.handlers.ExternalRetryHandler
import javax.inject.Inject

class ExternalRetryChain @Inject constructor(
    externalRetryHandler: ExternalRetryHandler,
) : HandlerChain(
    sequentialHandlers = listOf(externalRetryHandler),
    parallelHandlers = emptyList()
)
