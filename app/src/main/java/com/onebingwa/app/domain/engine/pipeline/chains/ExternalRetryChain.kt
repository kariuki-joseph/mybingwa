package com.onebingwa.app.domain.engine.pipeline.chains

import com.onebingwa.app.domain.engine.pipeline.handlers.AutoReplyHandler
import com.onebingwa.app.domain.engine.pipeline.handlers.ExternalRetryHandler
import javax.inject.Inject

class ExternalRetryChain @Inject constructor(
    externalRetryHandler: ExternalRetryHandler,
    autoReplyHandler: AutoReplyHandler
) : HandlerChain(
    sequentialHandlers = listOf(externalRetryHandler), // retry first
    parallelHandlers = listOf(autoReplyHandler) // auto-reply in parallel
)