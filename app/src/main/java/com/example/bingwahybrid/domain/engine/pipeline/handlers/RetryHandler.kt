package com.example.bingwahybrid.domain.engine.pipeline.handlers

import com.example.bingwahybrid.domain.engine.pipeline.TransactionHandler
import com.example.bingwahybrid.domain.engine.pipeline.chains.HandlerChain
import com.example.bingwahybrid.domain.model.Transaction
import com.example.bingwahybrid.domain.offers.enums.OfferType
import com.example.bingwahybrid.domain.repository.TransactionRepository
import com.example.bingwahybrid.domain.utils.isAlreadyRecommendedResponse
import com.example.bingwahybrid.domain.utils.isOkoaJahaziFailureResponse
import com.example.bingwahybrid.domain.utils.isSQLResponseError

class RetryHandler(
    private val transactionRepository: TransactionRepository
) : TransactionHandler {

    override suspend fun handle(transaction: Transaction, chain: HandlerChain): Transaction? {
        val response = transaction.responseMessage

        val shouldRetry = when {
            shouldRetryDataOffer(transaction, response) -> true
            shouldRetrySmsOffer(transaction, response) -> true
            else -> false
        }

        if (shouldRetry) {
            retryTransaction(transaction)
        }

        return transaction
    }

    private suspend fun retryTransaction(transaction: Transaction) {
        transactionRepository.transactionQueue.add(transaction)
    }


    private fun shouldRetryDataOffer(trans: Transaction, response: String): Boolean {
        return !isAlreadyRecommendedResponse(response) && !isOkoaJahaziFailureResponse(response) && trans.offer?.type == OfferType.DATA
    }

    private fun shouldRetrySmsOffer(trans: Transaction, response: String): Boolean {
        return isSQLResponseError(response)
    }
}
