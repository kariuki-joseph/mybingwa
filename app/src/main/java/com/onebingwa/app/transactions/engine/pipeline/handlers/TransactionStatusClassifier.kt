package com.onebingwa.app.transactions.engine.pipeline.handlers

import com.onebingwa.app.transactions.engine.pipeline.TransactionHandler
import com.onebingwa.app.transactions.engine.pipeline.chains.HandlerChain
import com.onebingwa.app.domain.enums.TransactionStatus
import com.onebingwa.app.transactions.domain.model.TransactionContext
import com.onebingwa.app.sms.domain.utils.isAlreadyRecommendedResponse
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