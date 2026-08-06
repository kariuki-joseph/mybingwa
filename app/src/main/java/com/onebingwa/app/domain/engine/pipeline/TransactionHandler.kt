package com.onebingwa.app.domain.engine.pipeline

import com.onebingwa.app.domain.engine.pipeline.chains.HandlerChain
import com.onebingwa.app.domain.model.TransactionContext

interface TransactionHandler {
    suspend fun handle(context: TransactionContext, chain: HandlerChain): TransactionContext?
}