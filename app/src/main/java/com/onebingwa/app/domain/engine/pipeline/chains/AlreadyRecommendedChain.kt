package com.onebingwa.app.domain.engine.pipeline.chains

import com.onebingwa.app.domain.engine.pipeline.handlers.AlreadyRecommendedHandler
import com.onebingwa.app.domain.engine.pipeline.handlers.AutoReplyHandler
import javax.inject.Inject

class AlreadyRecommendedChain @Inject constructor(
    private val alreadyRecommendedHandler: AlreadyRecommendedHandler,
    private val autoReplyHandler: AutoReplyHandler,
): HandlerChain (
    sequentialHandlers = listOf(),
    parallelHandlers = listOf(alreadyRecommendedHandler, autoReplyHandler)
)