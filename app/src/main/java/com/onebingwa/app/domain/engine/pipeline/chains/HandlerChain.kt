package com.onebingwa.app.domain.engine.pipeline.chains

import com.onebingwa.app.domain.engine.pipeline.TransactionHandler
import com.onebingwa.app.domain.model.TransactionContext
import com.onebingwa.app.domain.model.Transaction
import com.onebingwa.app.domain.enums.TransactionType
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope

open class HandlerChain(
    private val sequentialHandlers: List<TransactionHandler>,
    private val parallelHandlers: List<TransactionHandler>,
) {
    suspend fun proceed(transaction: Transaction?): Transaction? {
        val tx = transaction ?: return null
        val isDryRun = tx.type == TransactionType.DRY_RUN
        return proceed(
            TransactionContext(
                transaction = tx,
                isDryRun = isDryRun,
                shouldSendAutoReply = !isDryRun,
            ),
        )?.transaction
    }

    suspend fun proceed(context: TransactionContext): TransactionContext? {
        var current = context

        for (handler in sequentialHandlers) {
            current = handler.handle(current, this) ?: return null
            if (current.stopPipeline) return current
        }

        if (!current.stopPipeline) {
            coroutineScope {
                parallelHandlers.map { async { it.handle(current, this@HandlerChain) } }.awaitAll()
            }
        }

        return current
    }
}
