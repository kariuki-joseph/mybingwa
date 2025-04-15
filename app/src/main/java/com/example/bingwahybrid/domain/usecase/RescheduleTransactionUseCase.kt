package com.example.bingwahybrid.domain.usecase

import android.util.Log
import com.example.bingwahybrid.domain.enums.TransactionStatus
import com.example.bingwahybrid.domain.model.Offer
import com.example.bingwahybrid.domain.model.RescheduleInfo
import com.example.bingwahybrid.domain.model.Transaction
import com.example.bingwahybrid.domain.repository.TransactionRepository
import javax.inject.Inject

private const val TAG = "RescheduleTransactionUseCase"

class RescheduleTransactionUseCase @Inject constructor(
    private val createTransactionUseCase: CreateTransactionUseCase,
    private val deleteTransactionUseCase: DeleteTransactionUseCase,
    private val dialUssdUseCase: DialUssdUseCase,
    private val transactionRepository: TransactionRepository,
) {
    suspend operator fun invoke(
        originalTransaction: Transaction,
        time: Long,
        newOffer: Offer? = null,
        reason: String? = null,
    ) {
        try {
            val rescheduleMessage = reason ?: originalTransaction.responseMessage

            val scheduledTransaction = originalTransaction.copy(
                status = TransactionStatus.RESCHEDULED,
                offer = newOffer ?: originalTransaction.offer,
                responseMessage = rescheduleMessage,
                rescheduleInfo = RescheduleInfo(time = time)
            )

            deleteTransactionUseCase(originalTransaction.id, softDelete = false)
            createTransactionUseCase(scheduledTransaction)
            transactionRepository.ongoingTransactions.remove(scheduledTransaction.id)
            dialUssdUseCase(scheduledTransaction, time)
        } catch (e: Exception) {
            Log.d(TAG, e.message, e)
            throw e
        }
    }
}
