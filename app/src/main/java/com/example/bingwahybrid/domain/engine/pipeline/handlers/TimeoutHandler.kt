package com.example.bingwahybrid.domain.engine.pipeline.handlers

import com.example.bingwahybrid.domain.engine.pipeline.TransactionHandler
import com.example.bingwahybrid.domain.engine.pipeline.chains.HandlerChain
import com.example.bingwahybrid.domain.enums.TransactionStatus
import com.example.bingwahybrid.domain.model.Transaction
import com.example.bingwahybrid.domain.repository.TransactionRepository
import com.example.bingwahybrid.domain.usecase.UpdateTransactionUseCase
import javax.inject.Inject

class TimeoutHandler @Inject constructor(
    private val updateTransactionUseCase: UpdateTransactionUseCase,
    private val transactionRepository: TransactionRepository,
) : TransactionHandler {
    override suspend fun handle(transaction: Transaction, chain: HandlerChain): Transaction? {
        val updated = transaction.copy(
            status = TransactionStatus.FAILED,
            internalRetries = 0,
            responseMessage = "Failed: Transaction timed out"
        )

        // Mark as failed due to timeout
        updateTransactionUseCase(updated)

        // Reset retries
        transactionRepository.resetInternalRetriesForTransactionId(transaction.id)

        // pass the updated transaction to the next handler in the chain
        return updated
    }
}
