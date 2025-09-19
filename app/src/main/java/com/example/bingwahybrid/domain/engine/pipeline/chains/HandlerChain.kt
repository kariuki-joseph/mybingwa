package com.example.bingwahybrid.domain.engine.pipeline.chains

import com.example.bingwahybrid.domain.engine.pipeline.TransactionHandler
import com.example.bingwahybrid.domain.model.Transaction
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope

open class HandlerChain(
    private val sequentialHandlers: List<TransactionHandler>,
    private val parallelHandlers: List<TransactionHandler>,
) {
    suspend fun proceed(transaction: Transaction?): Transaction? {
        var current = transaction ?: return null

        for (handler in sequentialHandlers) {
            current = handler.handle(current, this) ?: return null
        }

        coroutineScope {
            parallelHandlers.map { async { it.handle(current, this@HandlerChain) } }.awaitAll()
        }

        return current
    }
}
