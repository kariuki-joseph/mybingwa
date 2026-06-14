package com.example.bingwahybrid.domain.engine.pipeline.chains

import com.example.bingwahybrid.domain.engine.pipeline.handlers.AutoSyncContactHandler
import com.example.bingwahybrid.domain.engine.pipeline.handlers.OfferTransitionPostProcessingHandler
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PostProcessingChain @Inject constructor(
    offerTransitionPostProcessingHandler: OfferTransitionPostProcessingHandler,
    autoSyncContactHandler: AutoSyncContactHandler,
) : HandlerChain(
    sequentialHandlers = listOf(offerTransitionPostProcessingHandler),
    parallelHandlers = listOf(autoSyncContactHandler),
)