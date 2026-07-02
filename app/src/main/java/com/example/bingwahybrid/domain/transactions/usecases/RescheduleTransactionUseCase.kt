package com.example.bingwahybrid.domain.transactions.usecases

import android.content.Context
import android.util.Log
import androidx.work.WorkManager
import com.example.bingwahybrid.domain.transactions.engine.DialUssdUseCase
import com.example.bingwahybrid.domain.enums.TransactionStatus
import com.example.bingwahybrid.domain.model.RescheduleInfo
import com.example.bingwahybrid.domain.model.Transaction
import com.example.bingwahybrid.domain.offers.model.Offer
import com.example.bingwahybrid.domain.portal.TransactionRelay
import com.example.bingwahybrid.domain.portal.events.TransactionEvent
import com.example.bingwahybrid.domain.transactions.repository.OngoingTransactionsRepository
import com.example.bingwahybrid.domain.transactions.repository.TransactionRepository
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
        ongoingTransactionsRepository.remove(transactionId)
        cancelScheduledTransactionWork(transactionId)
    }

    private fun cancelScheduledTransactionWork(transactionId: UUID) {
        WorkManager.getInstance(context).cancelAllWorkByTag(transactionId.toString())
    }
}