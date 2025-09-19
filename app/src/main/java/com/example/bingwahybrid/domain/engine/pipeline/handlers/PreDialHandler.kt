package com.example.bingwahybrid.domain.engine.pipeline.handlers

import com.example.bingwahybrid.domain.engine.pipeline.TransactionHandler
import com.example.bingwahybrid.domain.engine.pipeline.chains.HandlerChain
import com.example.bingwahybrid.domain.enums.TransactionStatus
import com.example.bingwahybrid.domain.model.Transaction
import com.example.bingwahybrid.domain.usecase.UpdateTransactionUseCase
import javax.inject.Inject

class PreDialHandler @Inject constructor(
    private val updateTransactionUseCase: UpdateTransactionUseCase,
) : TransactionHandler {

    override suspend fun handle(
        transaction: Transaction,
        chain: HandlerChain,
    ): Transaction? {

        val updatedTransaction = transaction.copy(status = TransactionStatus.PROCESSING)

        updateTransactionUseCase(updatedTransaction)

        return updatedTransaction
    }
}
