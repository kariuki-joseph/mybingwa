package com.example.bingwahybrid.domain.usecase

import android.util.Log
import com.example.bingwahybrid.domain.enums.TransactionStatus
import com.example.bingwahybrid.domain.model.Offer
import com.example.bingwahybrid.domain.model.RescheduleInfo
import com.example.bingwahybrid.domain.model.Transaction
import javax.inject.Inject

private const val TAG = "RescheduleTransactionUseCase"

class RescheduleTransactionUseCase @Inject constructor(
    private val createTransactionUseCase: CreateTransactionUseCase,
    private val updateTransactionStatusUseCase: UpdateTransactionStatusUseCase,
    private val deleteTransactionUseCase: DeleteTransactionUseCase,
    private val formatUssdUseCase: FormatUssdUseCase,
    private val dialUssdUseCase: DialUssdUseCase,

    ) {
    suspend operator fun invoke(originalTransaction: Transaction, newOffer: Offer, time: Long) {
        try {
            val customer = originalTransaction.customer
            val ussdCode = formatUssdUseCase(newOffer.ussdCode, customer.phone)
            val scheduledTransaction = originalTransaction.copy(
                status = TransactionStatus.RESCHEDULED,
                offer = newOffer,
                rescheduleInfo = RescheduleInfo(time = time)
            )

            deleteTransactionUseCase(originalTransaction.id)
            createTransactionUseCase(scheduledTransaction)
            dialUssdUseCase(ussdCode, "${scheduledTransaction.id}", time)
            updateTransactionStatusUseCase(
                scheduledTransaction.id,
                TransactionStatus.RESCHEDULED
            )
        } catch (e: Exception) {
            Log.d(TAG, e.message, e)
            throw e
        }
    }
}