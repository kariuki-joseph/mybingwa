package com.example.bingwahybrid.domain.engine.pipeline.handlers

import android.util.Log
import com.example.bingwahybrid.domain.engine.pipeline.TransactionHandler
import com.example.bingwahybrid.domain.engine.pipeline.chains.HandlerChain
import com.example.bingwahybrid.domain.enums.TransactionStatus
import com.example.bingwahybrid.domain.model.Transaction
import com.example.bingwahybrid.domain.usecase.UpdateTransactionUseCase
import javax.inject.Inject

private const val TAG = "FailureHandler"

class FailureHandler @Inject constructor(
    private val updateTransactionUseCase: UpdateTransactionUseCase,
) : TransactionHandler {
    override suspend fun handle(transaction: Transaction, chain: HandlerChain): Transaction? {
        Log.d(TAG, "FailureHandler invoked for transaction ${transaction.id}")
        // Mark transaction as failed in the repository
        val updated = transaction.copy(status = TransactionStatus.FAILED)
        updateTransactionUseCase(updated)

        return updated
    }
}
