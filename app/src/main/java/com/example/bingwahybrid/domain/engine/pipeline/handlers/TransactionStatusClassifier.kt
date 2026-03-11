package com.example.bingwahybrid.domain.engine.pipeline.handlers

import com.example.bingwahybrid.domain.engine.pipeline.TransactionHandler
import com.example.bingwahybrid.domain.engine.pipeline.chains.HandlerChain
import com.example.bingwahybrid.domain.enums.TransactionStatus
import com.example.bingwahybrid.domain.model.TransactionContext
import com.example.bingwahybrid.domain.sms.utils.isAlreadyRecommendedResponse
import javax.inject.Inject

class TransactionStatusClassifier @Inject constructor() : TransactionHandler {
    override suspend fun handle(
        context: TransactionContext,
        chain: HandlerChain
    ): TransactionContext? {
        val transaction = context.transaction

        if (isAlreadyRecommendedResponse(transaction.responseMessage)) {
            val updated = transaction.copy(status = TransactionStatus.FAILED_ALREADY_RECOMMENDED)
            return context.copy(transaction = updated)
        }

        return context
    }
}