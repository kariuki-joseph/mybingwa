package com.example.bingwahybrid.domain.engine.pipeline.chains

import com.example.bingwahybrid.domain.engine.pipeline.handlers.AutoSaveContactsHandler
import com.example.bingwahybrid.domain.engine.pipeline.handlers.OfferTransitionPostProcessingHandler
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PostProcessingChain @Inject constructor(
    offerTransitionPostProcessingHandler: OfferTransitionPostProcessingHandler,
    autoSaveContactsHandler: AutoSaveContactsHandler,
) : HandlerChain(
    sequentialHandlers = listOf(offerTransitionPostProcessingHandler),
    parallelHandlers = listOf(autoSaveContactsHandler),
)