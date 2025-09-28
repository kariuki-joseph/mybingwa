package com.example.bingwahybrid.domain.engine.pipeline.handlers

import com.example.bingwahybrid.domain.engine.FormatUssdUseCase
import com.example.bingwahybrid.domain.engine.pipeline.TransactionHandler
import com.example.bingwahybrid.domain.engine.pipeline.chains.HandlerChain
import com.example.bingwahybrid.domain.enums.TransactionStatus
import com.example.bingwahybrid.domain.model.TransactionContext
import com.example.bingwahybrid.domain.usecase.UpdateTransactionUseCase
import javax.inject.Inject

class PreDialHandler @Inject constructor(
    private val updateTransactionUseCase: UpdateTransactionUseCase,
    private val formatUssdUseCase: FormatUssdUseCase,
) : TransactionHandler {

    override suspend fun handle(
        context: TransactionContext,
        chain: HandlerChain,
    ): TransactionContext? {

        val ussdCode = context.transaction.let {
            formatUssdUseCase(
                it.offer?.ussdCode ?: "",
                it.customer.phone,
                it.amount
            )
        }

        val updatedTransaction = context.transaction.copy(
            status = TransactionStatus.PROCESSING
        )

        updateTransactionUseCase(updatedTransaction)

        return context.copy(
            transaction = updatedTransaction,
            ussdCode = ussdCode
        )
    }
}
