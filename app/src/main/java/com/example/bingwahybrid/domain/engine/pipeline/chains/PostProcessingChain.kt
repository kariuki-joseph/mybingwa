package com.example.bingwahybrid.domain.engine.pipeline.chains

import com.example.bingwahybrid.domain.engine.pipeline.handlers.AutoSaveContactsHandler
import javax.inject.Inject

class PostProcessingChain @Inject constructor(
    autoSaveContactsHandler: AutoSaveContactsHandler,
) : HandlerChain(
    sequentialHandlers = emptyList(),
    parallelHandlers = listOf(autoSaveContactsHandler),
)