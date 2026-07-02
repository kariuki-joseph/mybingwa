package com.example.bingwahybrid.domain.engine.pipeline.handlers

import com.example.bingwahybrid.domain.engine.pipeline.TransactionHandler
import com.example.bingwahybrid.domain.engine.pipeline.chains.HandlerChain
import com.example.bingwahybrid.domain.model.TransactionContext
import com.example.bingwahybrid.domain.transactions.usecases.UpdateTransactionUseCase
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