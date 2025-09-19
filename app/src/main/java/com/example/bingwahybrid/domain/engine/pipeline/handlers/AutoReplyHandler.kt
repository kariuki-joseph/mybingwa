package com.example.bingwahybrid.domain.engine.pipeline.handlers

import com.example.bingwahybrid.domain.engine.pipeline.TransactionHandler
import com.example.bingwahybrid.domain.engine.pipeline.chains.HandlerChain
import com.example.bingwahybrid.domain.enums.AutoReplyType
import com.example.bingwahybrid.domain.enums.TransactionStatus
import com.example.bingwahybrid.domain.model.Transaction
import com.example.bingwahybrid.domain.usecase.SendAutoReplyMessageUseCase
import com.example.bingwahybrid.domain.utils.isAlreadyRecommendedResponse
import com.example.bingwahybrid.domain.utils.isConnectionProblemResponse
import com.example.bingwahybrid.domain.utils.isOkoaJahaziFailureResponse
import com.example.bingwahybrid.domain.utils.isSQLResponseError
import com.example.bingwahybrid.domain.utils.isServiceUnavailableResponse
import com.example.bingwahybrid.domain.utils.isTryAgainLaterResponse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class AutoReplyHandler @Inject constructor(
    private val sendAutoReplyMessageUseCase: SendAutoReplyMessageUseCase,
) : TransactionHandler {

    override suspend fun handle(transaction: Transaction, chain: HandlerChain): Transaction? {
        withContext(Dispatchers.IO) {
            try {
                val type = determineAutoReplyType(transaction)

                type?.let {
                    sendAutoReplyMessageUseCase(transaction, it)
                }

            } catch (_: Exception) {
            }
        }

        return transaction
    }

    private fun determineAutoReplyType(transaction: Transaction): AutoReplyType? {
        return when (transaction.status) {
            TransactionStatus.SUCCESS -> AutoReplyType.SUCCESS

            TransactionStatus.FAILED -> {
                val response = transaction.responseMessage

                when {
                    isAlreadyRecommendedResponse(response) -> AutoReplyType.ALREADY_RECOMMENDED
                    isSQLResponseError(response) -> AutoReplyType.FAILED
                    isOkoaJahaziFailureResponse(response) -> AutoReplyType.FAILED
                    isConnectionProblemResponse(response) -> AutoReplyType.FAILED
                    isServiceUnavailableResponse(response) -> AutoReplyType.FAILED
                    isTryAgainLaterResponse(response) -> AutoReplyType.FAILED
                    else -> AutoReplyType.FAILED
                }
            }

            TransactionStatus.PAUSED -> AutoReplyType.APP_PAUSED
            TransactionStatus.BLOCKED -> AutoReplyType.CUSTOMER_BLOCKED
            TransactionStatus.UNMATCHED -> AutoReplyType.OFFER_UNAVAILABLE

            else -> null
        }
    }
}