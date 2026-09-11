package com.onebingwa.app.transactions.engine.pipeline.handlers

import com.onebingwa.app.transactions.engine.pipeline.TransactionHandler
import com.onebingwa.app.transactions.engine.pipeline.chains.HandlerChain
import com.onebingwa.app.transactions.domain.model.TransactionContext
import com.onebingwa.app.transactions.domain.usecases.UpdateTransactionUseCase
import javax.inject.Inject

private const val TAG = "UpdateTransactionHandler"

class UpdateTransactionHandler @Inject constructor(
    private val updateTransactionUseCase: UpdateTransactionUseCase,
) : TransactionHandler {

    override suspend fun handle(context: TransactionContext, chain: HandlerChain): TransactionContext? {
        updateTransactionUseCase(context.transaction)
        return context
    }
}