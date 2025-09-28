package com.example.bingwahybrid.domain.engine.pipeline.chains

import com.example.bingwahybrid.domain.engine.pipeline.TransactionHandler
import com.example.bingwahybrid.domain.model.TransactionContext
import com.example.bingwahybrid.domain.model.Transaction
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope

open class HandlerChain(
    private val sequentialHandlers: List<TransactionHandler>,
    private val parallelHandlers: List<TransactionHandler>,
) {
    suspend fun proceed(transaction: Transaction?): Transaction? {
        val initialContext = transaction?.let { TransactionContext(it) } ?: return null
        return proceed(initialContext)?.transaction
    }

    suspend fun proceed(context: TransactionContext): TransactionContext? {
        var current = context

        for (handler in sequentialHandlers) {
            current = handler.handle(current, this) ?: return null
        }

        coroutineScope {
            parallelHandlers.map { async { it.handle(current, this@HandlerChain) } }.awaitAll()
        }

        return current
    }
}
