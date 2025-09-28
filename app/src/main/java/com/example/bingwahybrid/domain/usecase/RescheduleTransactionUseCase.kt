package com.example.bingwahybrid.domain.usecase

import android.util.Log
import com.example.bingwahybrid.domain.engine.DialUssdUseCase
import com.example.bingwahybrid.domain.enums.TransactionStatus
import com.example.bingwahybrid.domain.model.RescheduleInfo
import com.example.bingwahybrid.domain.model.Transaction
import com.example.bingwahybrid.domain.offers.model.Offer
import com.example.bingwahybrid.domain.portal.TransactionRelay
import com.example.bingwahybrid.domain.portal.events.TransactionEvent
import com.example.bingwahybrid.domain.repository.TransactionRepository
import javax.inject.Inject

private const val TAG = "RescheduleTransactionUseCase"

class RescheduleTransactionUseCase @Inject constructor(
    private val createTransactionUseCase: CreateTransactionUseCase,
    private val deleteTransactionUseCase: DeleteTransactionUseCase,
    private val dialUssdUseCase: DialUssdUseCase,
    private val transactionRepository: TransactionRepository,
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
            val rescheduleMessage = reason ?: originalTransaction.responseMessage

            val scheduledTransaction = originalTransaction.copy(
                status = TransactionStatus.RESCHEDULED,
                offer = newOffer ?: originalTransaction.offer,
                responseMessage = rescheduleMessage,
                rescheduleInfo = RescheduleInfo(time = time),
                internalRetries = 0,
                externalRetries = if (incrementExternalRetries) {
                    originalTransaction.externalRetries + 1
                } else {
                    originalTransaction.externalRetries
                }
            )

            transactionRepository.ongoingTransactions.remove(scheduledTransaction.id)
            deleteTransactionUseCase(originalTransaction.id, softDelete = false)
            createTransactionUseCase(scheduledTransaction)

            transactionRepository.updateTransactionFields(
                transactionId = originalTransaction.id,
                status = TransactionStatus.RESCHEDULED,
                responseMessage = rescheduleMessage
            )

            dialUssdUseCase(scheduledTransaction, time)

            val event = TransactionEvent.Rescheduled(
                originalTransaction.id,
                time,
                offerId = newOffer?.id
            )

            transactionRelay.send(event)

            return scheduledTransaction

        } catch (e: Exception) {
            Log.d(TAG, e.message, e)
            throw e
        }
    }
}