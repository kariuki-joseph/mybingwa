package com.onebingwa.app.transactions.engine.pipeline.handlers

import android.util.Log
import com.onebingwa.app.transactions.engine.pipeline.TransactionHandler
import com.onebingwa.app.transactions.engine.pipeline.chains.HandlerChain
import com.onebingwa.app.transactions.engine.utils.isNonRetriableResponse
import com.onebingwa.app.domain.enums.ProcessingMode
import com.onebingwa.app.domain.enums.TransactionStatus
import com.onebingwa.app.transactions.domain.model.TransactionContext
import com.onebingwa.app.offers.domain.enums.OfferType
import com.onebingwa.app.transactions.domain.repository.OngoingTransactionsRepository
import com.onebingwa.app.settings.domain.repository.SettingsRepository
import com.onebingwa.app.sms.domain.utils.isInsufficientBalanceResponse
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
        if (context.isDryRun) {
            return context
        }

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
            return null //stop here → do NOT proceed further
        }

        // retry exhausted → continue pipeline normally
        return context
    }
}
