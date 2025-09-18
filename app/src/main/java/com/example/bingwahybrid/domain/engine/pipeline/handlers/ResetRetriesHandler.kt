package com.example.bingwahybrid.domain.engine.pipeline.handlers

import android.util.Log
import com.example.bingwahybrid.domain.engine.pipeline.TransactionHandler
import com.example.bingwahybrid.domain.engine.pipeline.chains.HandlerChain
import com.example.bingwahybrid.domain.model.Transaction
import com.example.bingwahybrid.domain.repository.TransactionRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

private const val TAG = "ResetRetriesHandler"

class ResetRetriesHandler @Inject constructor(
    private val transactionRepository: TransactionRepository,
) : TransactionHandler {
    override suspend fun handle(transaction: Transaction, chain: HandlerChain): Transaction? {
        Log.d(TAG, "Reset retries handler invoked for transaction ${transaction.id}")
        val updated = transaction.copy(internalRetries = 0)

        withContext(Dispatchers.IO) {
            transactionRepository.resetInternalRetriesForTransactionId(transaction.id)
        }

        return updated
    }
}