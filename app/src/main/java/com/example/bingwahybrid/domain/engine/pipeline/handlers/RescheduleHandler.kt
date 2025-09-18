package com.example.bingwahybrid.domain.engine.pipeline.handlers

import android.util.Log
import com.example.bingwahybrid.domain.engine.pipeline.TransactionHandler
import com.example.bingwahybrid.domain.engine.pipeline.chains.HandlerChain
import com.example.bingwahybrid.domain.enums.TransactionType
import com.example.bingwahybrid.domain.model.Transaction
import com.example.bingwahybrid.domain.usecase.RescheduleTransactionUseCase
import com.example.bingwahybrid.domain.utils.getTimeAfterMinutes
import com.example.bingwahybrid.domain.utils.isConnectionProblemResponse
import com.example.bingwahybrid.domain.utils.isServiceUnavailableResponse
import javax.inject.Inject

private const val TAG = "RescheduleHandler"

class RescheduleHandler @Inject constructor(
    private val rescheduleTransactionUseCase: RescheduleTransactionUseCase,
) : TransactionHandler {
    override suspend fun handle(transaction: Transaction, chain: HandlerChain): Transaction? {

        Log.d(TAG, "Reschedule handler invoked for transaction ${transaction.id}")
        Log.d(TAG, "Response message: ${transaction.responseMessage}")

        val excludedTransactionTypes = setOf(
            TransactionType.AIRTIME_BALANCE_CHECK,
            TransactionType.SUBSCRIPTION_RENEWAL
        )

        if (!excludedTransactionTypes.contains(transaction.type)) {
            when {
                isConnectionProblemResponse(transaction.responseMessage) -> {
                    rescheduleTransactionUseCase(
                        transaction,
                        time = getTimeAfterMinutes(3),
                        reason = "Rescheduled. Timeout or connection problem"
                    )
                }

                isServiceUnavailableResponse(transaction.responseMessage) -> {
                    rescheduleTransactionUseCase(
                        transaction,
                        time = getTimeAfterMinutes(3),
                        reason = "Rescheduled. Timeout or service unavailable"
                    )
                }
            }
        }

        return transaction
    }
}