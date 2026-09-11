package com.onebingwa.app.domain.transactions.usecases

import android.util.Log
import com.onebingwa.app.domain.enums.TransactionStatus
import com.onebingwa.app.domain.enums.TransactionType
import com.onebingwa.app.domain.enums.isTerminal
import com.onebingwa.app.domain.model.Transaction
import com.onebingwa.app.domain.portal.TransactionRelay
import com.onebingwa.app.domain.portal.events.TransactionEvent
import com.onebingwa.app.domain.transactions.guards.TransactionStatusTransitionPolicy
import com.onebingwa.app.domain.transactions.repository.OngoingTransactionsRepository
import com.onebingwa.app.domain.statistics.repository.StatisticsRepository
import com.onebingwa.app.domain.transactions.repository.TransactionRepository
import com.onebingwa.app.kubelet.domain.AirtimeBalanceDiff
import javax.inject.Inject

private const val TAG = "UpdateTransactionUC"

class UpdateTransactionUseCase @Inject constructor(
    private val transactionRepository: TransactionRepository,
    private val ongoingTransactionsRepository: OngoingTransactionsRepository,
    private val statisticsRepository: StatisticsRepository,
    private val transactionRelay: TransactionRelay,
    private val transitionPolicy: TransactionStatusTransitionPolicy,
    private val airtimeDiff: AirtimeBalanceDiff,
) {
    suspend operator fun invoke(
        updatedTransaction: Transaction,
        persistResponse: Boolean = true,
    ) {
        try {
            if (!transitionPolicy.isTransitionAllowed(
                    transactionId = updatedTransaction.id,
                    offerId = updatedTransaction.offer?.id,
                    targetStatus = updatedTransaction.status,
                )
            ) {
                return
            }

            val responseMessage = updatedTransaction.responseMessage
                .trim()
                .takeIf { persistResponse && it.isNotBlank() }

            transactionRepository.updateTransactionFields(
                updatedTransaction.id,
                status = updatedTransaction.status,
                responseMessage = responseMessage,
                internalRetries = updatedTransaction.internalRetries,
                externalRetries = updatedTransaction.externalRetries
            )

            if (updatedTransaction.status.isTerminal()) {
                ongoingTransactionsRepository.remove(updatedTransaction.id)
            }

            if (updatedTransaction.status == TransactionStatus.SUCCESS) {
                val shouldNotIncrementAirtimeUsageList = listOf(
                    TransactionType.AIRTIME_BALANCE_CHECK,
                    TransactionType.DRY_RUN,
                )

                if (updatedTransaction.type !in shouldNotIncrementAirtimeUsageList) {
                    updatedTransaction.offer?.let { offer ->
                        statisticsRepository.addAirtimeUsedToday(offer.price.toDouble())
                    }
                    airtimeDiff.invalidate()
                }
            }

            val event = TransactionEvent.StatusChanged(
                transactionId = updatedTransaction.id,
                status = updatedTransaction.status,
                message = updatedTransaction.responseMessage
            )

            transactionRelay.send(event)
        } catch (e: Exception) {
            Log.e(TAG, e.message, e)
            throw e
        }
    }
}