package com.onebingwa.app.transactions.engine.pipeline

import com.onebingwa.app.transactions.engine.pipeline.chains.HandlerChain
import com.onebingwa.app.transactions.domain.model.TransactionContext

interface TransactionHandler {
    suspend fun handle(context: TransactionContext, chain: HandlerChain): TransactionContext?
}