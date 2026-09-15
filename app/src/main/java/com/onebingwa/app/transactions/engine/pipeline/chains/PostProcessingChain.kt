package com.onebingwa.app.transactions.engine.pipeline.chains

import javax.inject.Inject
import javax.inject.Singleton

/**
 * Post-dial side effects. Contact auto-save is intentionally not part of transaction
 * processing — contacts are only saved via explicit inbound server commands.
 */
@Singleton
class PostProcessingChain @Inject constructor() : HandlerChain(
    sequentialHandlers = listOf(),
    parallelHandlers = listOf(),
)
