package com.onebingwa.app.transactions.engine.pipeline.chains

import com.onebingwa.app.transactions.engine.pipeline.handlers.AlreadyRecommendedHandler
import javax.inject.Inject

class AlreadyRecommendedChain @Inject constructor(
    private val alreadyRecommendedHandler: AlreadyRecommendedHandler,
) : HandlerChain(
    sequentialHandlers = listOf(),
    parallelHandlers = listOf(alreadyRecommendedHandler)
)
