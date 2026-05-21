package com.example.bingwahybrid.domain.usecase

import android.content.Context
import android.util.Log
import androidx.work.WorkManager
import com.example.bingwahybrid.domain.engine.DialUssdUseCase
import com.example.bingwahybrid.domain.enums.TransactionStatus
import com.example.bingwahybrid.domain.model.RescheduleInfo
import com.example.bingwahybrid.domain.model.Transaction
import com.example.bingwahybrid.domain.offers.model.Offer
import com.example.bingwahybrid.domain.portal.TransactionRelay
import com.example.bingwahybrid.domain.portal.events.TransactionEvent
import com.example.bingwahybrid.domain.repository.TransactionRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.UUID
import javax.inject.Inject

private const val TAG = "RescheduleTransactionUseCase"

class RescheduleTransactionUseCase @Inject constructor(
    @ApplicationContext private val context: Context,
    private val transactionRepository: TransactionRepository,
    private val dialUssdUseCase: DialUssdUseCase,
    private val transactionRelay: TransactionRelay,
) {
    suspend operator fun invoke(
        originalTransaction: Transaction,
        time: Long,
        newOffer: Offer? = null,
        reason: String? = null,
        incrementExternalRetries: Boolean = true,
    ): Transaction {
        try {
            clearInFlightProcessing(originalTransaction.id)

            val rescheduleMessage = reason ?: originalTransaction.responseMessage
            val externalRetries = if (incrementExternalRetries) {
                originalTransaction.externalRetries + 1
            } else {
                originalTransaction.externalRetries
            }

            newOffer?.let {
                transactionRepository.updateTransactionOffer(originalTransaction.id, it.id)
            }

            val rescheduled = transactionRepository.updateTransactionReschedule(
                transactionId = originalTransaction.id,
                rescheduleInfo = RescheduleInfo(time = time),
                status = TransactionStatus.RESCHEDULED,
                responseMessage = rescheduleMessage,
                internalRetries = 0,
                externalRetries = externalRetries,
            )

            dialUssdUseCase(rescheduled, time)

            transactionRelay.send(
                TransactionEvent.Rescheduled(
                    rescheduled.id,
                    time,
                    offerId = rescheduled.offer?.id,
                )
            )

            return rescheduled
        } catch (e: Exception) {
            Log.e(TAG, e.message, e)
            throw e
        }
    }

    private fun clearInFlightProcessing(transactionId: UUID) {
        transactionRepository.ongoingTransactions.remove(transactionId)
        transactionRepository.transactionQueue.removeIf { it.id == transactionId }
        cancelScheduledTransactionWork(transactionId)
    }

    private fun cancelScheduledTransactionWork(transactionId: UUID) {
        WorkManager.getInstance(context).cancelAllWorkByTag(transactionId.toString())
    }
}