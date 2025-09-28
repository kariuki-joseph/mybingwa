package com.example.bingwahybrid.domain.engine.pipeline.chains

import com.example.bingwahybrid.domain.engine.pipeline.handlers.AlreadyRecommendedHandler
import com.example.bingwahybrid.domain.engine.pipeline.handlers.AutoReplyHandler
import javax.inject.Inject

class AlreadyRecommendedChain @Inject constructor(
    private val alreadyRecommendedHandler: AlreadyRecommendedHandler,
    private val autoReplyHandler: AutoReplyHandler,
): HandlerChain (
    sequentialHandlers = listOf(),
    parallelHandlers = listOf(alreadyRecommendedHandler, autoReplyHandler)
)