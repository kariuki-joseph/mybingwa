package com.example.bingwahybrid.domain.engine.pipeline.handlers

import android.util.Log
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

private const val TAG = "AutoReplyHandler"
class AutoReplyHandler @Inject constructor(
    private val sendAutoReplyMessageUseCase: SendAutoReplyMessageUseCase,
) : TransactionHandler {

    override suspend fun handle(transaction: Transaction, chain: HandlerChain): Transaction? {
        Log.d(TAG, "AutoReply handler invoked for transaction ${transaction.id}")
        withContext(Dispatchers.IO) {
            try {
                val type = determineAutoReplyType(transaction)

                type?.let {
                    sendAutoReplyMessageUseCase(transaction, it)
                }

            } catch (e: Exception) {
                Log.e("SendAutoReplyHandler", "Error sending auto-reply: ${e.message}", e)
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
                    // Customer already recommended → send ALREADY_RECOMMENDED
                    isAlreadyRecommendedResponse(response) -> AutoReplyType.ALREADY_RECOMMENDED

                    // SQL/system retry errors → still FAILED reply to customer
                    isSQLResponseError(response) -> AutoReplyType.FAILED

                    // Okoa Jahazi (debt/loan issues) → still FAILED
                    isOkoaJahaziFailureResponse(response) -> AutoReplyType.FAILED

                    // Service/network issues → still FAILED reply
                    isConnectionProblemResponse(response) -> AutoReplyType.FAILED
                    isServiceUnavailableResponse(response) -> AutoReplyType.FAILED
                    isTryAgainLaterResponse(response) -> AutoReplyType.FAILED

                    else -> AutoReplyType.FAILED
                }
            }

            TransactionStatus.PAUSED -> AutoReplyType.APP_PAUSED
            TransactionStatus.BLOCKED -> AutoReplyType.CUSTOMER_BLOCKED
            TransactionStatus.UNMATCHED -> AutoReplyType.OFFER_UNAVAILABLE

            else -> null // No auto-reply for PROCESSING or other intermediate states
        }
    }
}
