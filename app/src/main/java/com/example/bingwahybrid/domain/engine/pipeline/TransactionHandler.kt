package com.example.bingwahybrid.domain.engine.pipeline

import com.example.bingwahybrid.domain.engine.pipeline.chains.HandlerChain
import com.example.bingwahybrid.domain.model.TransactionContext

interface TransactionHandler {
    suspend fun handle(context: TransactionContext, chain: HandlerChain): TransactionContext?
}