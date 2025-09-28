package com.example.bingwahybrid.domain.engine.pipeline.handlers

import android.util.Log
import com.example.bingwahybrid.domain.engine.pipeline.TransactionHandler
import com.example.bingwahybrid.domain.engine.pipeline.chains.HandlerChain
import com.example.bingwahybrid.domain.engine.utils.isNonRetriableResponse
import com.example.bingwahybrid.domain.enums.TransactionStatus
import com.example.bingwahybrid.domain.model.TransactionContext
import com.example.bingwahybrid.domain.offers.enums.OfferType
import com.example.bingwahybrid.domain.repository.TransactionRepository
import javax.inject.Inject

private const val TAG = "InternalRetryHandler"

class InternalRetryHandler @Inject constructor(
    private val transactionRepository: TransactionRepository,
) : TransactionHandler {

    override suspend fun handle(
        context: TransactionContext,
        chain: HandlerChain
    ): TransactionContext? {
        val transaction = context.transaction
        val offer = transaction.offer ?: return context // just pass along

        // non-retriable response codes should not be retried
        if (isNonRetriableResponse(transaction.responseMessage)) {
            return context
        }

        val maxRetries = when (offer.type) {
            OfferType.DATA -> 10
            OfferType.SMS -> 1
            OfferType.VOICE -> 1
            else -> 0
        }

        if (transaction.internalRetries < maxRetries) {
            val retried = transaction.copy(
                internalRetries = transaction.internalRetries + 1,
                status = TransactionStatus.SCHEDULED
            )

            transactionRepository.transactionQueue.add(retried)

            Log.d(
                TAG,
                "Retrying transaction ${transaction.id}, attempt ${retried.internalRetries}/$maxRetries"
            )
            return null //stop here → do NOT proceed further
        }

        // retry exhausted → continue pipeline normally
        return context
    }
}
