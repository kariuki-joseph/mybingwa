package com.example.bingwahybrid.domain.engine.pipeline

import com.example.bingwahybrid.domain.engine.pipeline.chains.HandlerChain
import com.example.bingwahybrid.domain.model.Transaction

interface TransactionHandler {
    suspend fun handle(transaction: Transaction, chain: HandlerChain): Transaction?
}