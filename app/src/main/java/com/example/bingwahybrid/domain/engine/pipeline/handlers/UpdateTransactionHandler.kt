package com.example.bingwahybrid.domain.engine.pipeline.handlers

import android.util.Log
import com.example.bingwahybrid.domain.engine.pipeline.TransactionHandler
import com.example.bingwahybrid.domain.engine.pipeline.chains.HandlerChain
import com.example.bingwahybrid.domain.model.TransactionContext
import com.example.bingwahybrid.domain.usecase.UpdateTransactionUseCase
import javax.inject.Inject

private const val TAG = "UpdateTransactionHandler"

class UpdateTransactionHandler @Inject constructor(
    private val updateTransactionUseCase: UpdateTransactionUseCase,
) : TransactionHandler {

    override suspend fun handle(context: TransactionContext, chain: HandlerChain): TransactionContext? {
        Log.d(TAG, "Updating transaction ${context.transaction.id} with status ${context.transaction.status}")
        updateTransactionUseCase(context.transaction)
        return context
    }
}