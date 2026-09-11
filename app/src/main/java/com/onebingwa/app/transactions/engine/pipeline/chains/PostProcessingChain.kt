package com.onebingwa.app.transactions.engine.pipeline.chains

import com.onebingwa.app.transactions.engine.pipeline.handlers.AutoSyncContactHandler
import com.onebingwa.app.transactions.engine.pipeline.handlers.OfferTransitionPostProcessingHandler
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