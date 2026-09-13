package com.onebingwa.app.transactions.domain.usecases

import android.content.Context
import android.util.Log
import androidx.work.WorkManager
import com.onebingwa.app.transactions.engine.DialUssdUseCase
import com.onebingwa.app.domain.enums.TransactionStatus
import com.onebingwa.app.transactions.domain.model.RescheduleInfo
import com.onebingwa.app.transactions.domain.model.Transaction
import com.onebingwa.app.offers.domain.model.Offer
import com.onebingwa.app.transactions.domain.repository.OngoingTransactionsRepository
import com.onebingwa.app.transactions.domain.repository.TransactionRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.UUID
import javax.inject.Inject

private const val TAG = "RescheduleTransactionUseCase"

class RescheduleTransactionUseCase @Inject constructor(
    @ApplicationContext private val context: Context,
    private val transactionRepository: TransactionRepository,
    private val ongoingTransactionsRepository: OngoingTransactionsRepository,
    private val updateTransactionUseCase: UpdateTransactionUseCase,
    private val dialUssdUseCase: DialUssdUseCase,
) {
    suspend operator fun invoke(
        originalTransaction: Transaction,
        time: Long,
        newOffer: Offer? = null,
        reason: String? = null,
        incrementExternalRetries: Boolean = true,
    ): Transaction {
        try {
            // Reschedule mutates persisted reschedule metadata; refuse missing aggregates.
            val persisted = transactionRepository.getTransactionById(originalTransaction.id)
            if (persisted == null) {
                Log.e(
                    TAG,
                    "Cannot reschedule transaction ${originalTransaction.id}: not found in store",
                )
                return originalTransaction
            }

            clearInFlightProcessing(originalTransaction.id)

            val externalRetries = if (incrementExternalRetries) {
                originalTransaction.externalRetries + 1
            } else {
                originalTransaction.externalRetries
            }

            newOffer?.let {
                transactionRepository.swapOffer(originalTransaction.id, it.id)
            }

            val updatedTransaction = originalTransaction.copy(
                status = TransactionStatus.RESCHEDULED,
                internalRetries = 0,
                externalRetries = externalRetries,
                offer = newOffer ?: originalTransaction.offer,
            )

            val rescheduleReason = reason?.trim()?.takeIf { it.isNotBlank() }

            updateTransactionUseCase(
                updatedTransaction = rescheduleReason
                    ?.let { updatedTransaction.copy(responseMessage = it) }
                    ?: updatedTransaction,
                persistResponse = rescheduleReason != null,
            )

            transactionRepository.updateRescheduleInfo(
                originalTransaction.id,
                RescheduleInfo(time = time)
            )

            val rescheduled = transactionRepository.getTransactionById(originalTransaction.id)
                ?: updatedTransaction.copy(
                    rescheduleInfo = RescheduleInfo(time = time),
                    responseMessage = rescheduleReason ?: updatedTransaction.responseMessage,
                )

            dialUssdUseCase(rescheduled, time)

            return rescheduled
        } catch (e: Exception) {
            Log.e(TAG, e.message, e)
            throw e
        }
    }

    private fun clearInFlightProcessing(transactionId: UUID) {
        ongoingTransactionsRepository.remove(transactionId)
        cancelScheduledTransactionWork(transactionId)
    }

    private fun cancelScheduledTransactionWork(transactionId: UUID) {
        WorkManager.getInstance(context).cancelAllWorkByTag(transactionId.toString())
    }
}
