package com.onebingwa.app.transactions.engine.pipeline.chains

import com.onebingwa.app.transactions.engine.pipeline.handlers.UpdateTransactionHandler
import javax.inject.Inject

class FailureChain @Inject constructor(
    updateTransactionHandler: UpdateTransactionHandler,
) : HandlerChain(
    sequentialHandlers = emptyList(),
    parallelHandlers = listOf(updateTransactionHandler)
)
