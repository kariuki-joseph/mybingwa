package com.onebingwa.app.domain.engine.pipeline.handlers

import com.onebingwa.app.domain.engine.pipeline.TransactionHandler
import com.onebingwa.app.domain.engine.pipeline.chains.HandlerChain
import com.onebingwa.app.domain.enums.TransactionStatus
import com.onebingwa.app.domain.model.TransactionContext
import com.onebingwa.app.domain.sms.utils.isAlreadyRecommendedResponse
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