package com.onebingwa.app.domain.engine.pipeline.chains

import com.onebingwa.app.domain.engine.pipeline.handlers.AutoReplyHandler
import com.onebingwa.app.domain.engine.pipeline.handlers.UpdateTransactionHandler
import javax.inject.Inject

class FailureChain @Inject constructor(
    updateTransactionHandler: UpdateTransactionHandler,
    autoReplyHandler: AutoReplyHandler,
    ) : HandlerChain(
    sequentialHandlers = emptyList(),
    parallelHandlers = listOf(updateTransactionHandler, autoReplyHandler)
)