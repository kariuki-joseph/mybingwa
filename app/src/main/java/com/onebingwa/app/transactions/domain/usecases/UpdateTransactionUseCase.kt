package com.onebingwa.app.transactions.domain.usecases

import android.util.Log
import com.onebingwa.app.domain.enums.TransactionStatus
import com.onebingwa.app.domain.enums.TransactionType
import com.onebingwa.app.domain.enums.isTerminal
import com.onebingwa.app.kubelet.domain.AirtimeBalanceDiff
import com.onebingwa.app.transactions.domain.guards.TransactionStatusTransitionPolicy
import com.onebingwa.app.transactions.domain.model.Transaction
import com.onebingwa.app.transactions.domain.repository.OngoingTransactionsRepository
import com.onebingwa.app.transactions.domain.repository.TransactionRepository
import javax.inject.Inject

private const val TAG = "UpdateTransactionUC"

class UpdateTransactionUseCase @Inject constructor(
    private val transactionRepository: TransactionRepository,
    private val ongoingTransactionsRepository: OngoingTransactionsRepository,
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
                val shouldNotInvalidateAirtime = listOf(
                    TransactionType.AIRTIME_BALANCE_CHECK,
                    TransactionType.DRY_RUN,
                )

                if (updatedTransaction.type !in shouldNotInvalidateAirtime) {
                    airtimeDiff.invalidate()
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, e.message, e)
            throw e
        }
    }
}
