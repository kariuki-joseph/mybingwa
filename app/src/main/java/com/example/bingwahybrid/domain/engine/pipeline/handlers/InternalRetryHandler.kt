package com.example.bingwahybrid.domain.engine.pipeline.handlers

import android.util.Log
import com.example.bingwahybrid.domain.engine.pipeline.TransactionHandler
import com.example.bingwahybrid.domain.engine.pipeline.chains.HandlerChain
import com.example.bingwahybrid.domain.engine.utils.isNonRetriableResponse
import com.example.bingwahybrid.domain.enums.ProcessingMode
import com.example.bingwahybrid.domain.enums.TransactionStatus
import com.example.bingwahybrid.domain.model.TransactionContext
import com.example.bingwahybrid.domain.offers.enums.OfferType
import com.example.bingwahybrid.domain.transactions.repository.OngoingTransactionsRepository
import com.example.bingwahybrid.domain.settings.repository.SettingsRepository
import com.example.bingwahybrid.domain.sms.utils.isInsufficientBalanceResponse
import javax.inject.Inject

private const val TAG = "InternalRetryHandler"

class InternalRetryHandler @Inject constructor(
    private val ongoingTransactionsRepository: OngoingTransactionsRepository,
    private val settingsRepository: SettingsRepository,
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

        if(isInsufficientBalanceResponse(transaction.responseMessage)){
            return context
        }

        val maxRetries = when (settingsRepository.processingMode.value) {
            ProcessingMode.EXPRESS -> {
                when (offer.type) {
                    OfferType.DATA -> 10
                    OfferType.SMS -> 2
                    OfferType.VOICE -> 1
                    else -> 0
                }
            }

            ProcessingMode.ADVANCED -> {
                when (offer.type) {
                    OfferType.DATA -> 3
                    OfferType.SMS -> 1
                    OfferType.VOICE -> 1
                    else -> 0
                }
            }

            ProcessingMode.HYBRID -> {
                when (offer.type) {
                    OfferType.DATA -> 5
                    OfferType.SMS -> 1
                    OfferType.VOICE -> 1
                    else -> 0
                }
            }
        }


        if (transaction.internalRetries < maxRetries) {
            val retried = transaction.copy(
                internalRetries = transaction.internalRetries + 1,
                status = TransactionStatus.SCHEDULED
            )

            ongoingTransactionsRepository.requeue(retried)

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
