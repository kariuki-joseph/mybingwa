package com.example.bingwahybrid.domain.usecase

import android.util.Log
import com.example.bingwahybrid.domain.enums.TransactionStatus
import com.example.bingwahybrid.domain.enums.TransactionType
import com.example.bingwahybrid.domain.model.Transaction
import com.example.bingwahybrid.domain.portal.TransactionRelay
import com.example.bingwahybrid.domain.portal.events.TransactionEvent
import com.example.bingwahybrid.domain.repository.StatisticsRepository
import com.example.bingwahybrid.domain.repository.TransactionRepository
import javax.inject.Inject

private const val TAG = "UpdateTransactionUC"

class UpdateTransactionUseCase @Inject constructor(
    private val transactionRepository: TransactionRepository,
    private val statisticsRepository: StatisticsRepository,
    private val transactionRelay: TransactionRelay,
) {
    suspend operator fun invoke(
        updatedTransaction: Transaction,
        persistResponse: Boolean = true,
    ) {
        try {
            transactionRepository.updateTransactionFields(
                updatedTransaction.id,
                status = updatedTransaction.status,
                responseMessage = updatedTransaction.responseMessage.takeIf { persistResponse },
                internalRetries = updatedTransaction.internalRetries,
                externalRetries = updatedTransaction.externalRetries
            )

            if (updatedTransaction.status == TransactionStatus.SUCCESS) {
                val shouldNotIncrementAirtimeUsageList = listOf(
                    TransactionType.AIRTIME_BALANCE_CHECK
                )

                if (updatedTransaction.type !in shouldNotIncrementAirtimeUsageList) {
                    updatedTransaction.offer?.let { offer ->
                        statisticsRepository.addAirtimeUsedToday(offer.price.toDouble())
                    }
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
        }
    }
}