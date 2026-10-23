package com.onebingwa.app.transactions.engine.pipeline.handlers

import com.onebingwa.app.domain.enums.TransactionStatus
import com.onebingwa.app.offers.domain.model.OfferSettings
import com.onebingwa.app.sms.domain.utils.isInsufficientBalanceResponse
import com.onebingwa.app.transactions.domain.model.TransactionContext
import com.onebingwa.app.transactions.domain.repository.OngoingTransactionsRepository
import com.onebingwa.app.transactions.engine.pipeline.TransactionHandler
import com.onebingwa.app.transactions.engine.pipeline.chains.HandlerChain
import com.onebingwa.app.transactions.engine.utils.isNonRetriableResponse
import com.onebingwa.app.transactions.engine.utils.isTimeoutFailure
import com.onebingwa.app.transactions.ussd.domain.repository.OfferSession
import javax.inject.Inject

class InternalRetryHandler @Inject constructor(
    private val ongoingTransactionsRepository: OngoingTransactionsRepository,
    private val offerSession: OfferSession,
) : TransactionHandler {

    override suspend fun handle(
        context: TransactionContext,
        chain: HandlerChain
    ): TransactionContext? {
        if (context.isDryRun) {
            return context
        }

        val transaction = context.transaction
        if (transaction.offer == null) return context

        if (isTimeoutFailure(transaction.responseMessage)) {
            return context
        }

        if (isNonRetriableResponse(transaction.responseMessage)) {
            return context
        }

        if (isInsufficientBalanceResponse(transaction.responseMessage)) {
            return context
        }

        if (offerSession.hasReachedCheckout()) {
            return context
        }

        val maxRetries = OfferSettings.PRE_CHECKOUT_INTERNAL_RETRIES
        if (transaction.internalRetries < maxRetries) {
            val retried = transaction.copy(
                internalRetries = transaction.internalRetries + 1,
                status = TransactionStatus.SCHEDULED
            )
            ongoingTransactionsRepository.requeue(retried)
            return null
        }

        return context
    }
}
