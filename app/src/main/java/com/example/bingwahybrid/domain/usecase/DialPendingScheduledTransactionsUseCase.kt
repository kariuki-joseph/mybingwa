package com.example.bingwahybrid.domain.usecase

import android.util.Log
import com.example.bingwahybrid.domain.enums.TransactionStatus
import com.example.bingwahybrid.domain.repository.TransactionRepository
import java.util.UUID
import javax.inject.Inject

private const val TAG = "DialPendingScheduledTransactions"

class DialPendingScheduledTransactionsUseCase @Inject constructor(
    private val transactionRepository: TransactionRepository,
    private val dialUssdUseCase: DialUssdUseCase,
) {
    suspend operator fun invoke() {
        try {
            val ongoingTransactions: Set<UUID> = transactionRepository.ongoingTransactions
            val pendingTransactions =
                transactionRepository.getTransactionsByStatus(TransactionStatus.SCHEDULED)

            val transactionsToDial = pendingTransactions
                .filterNot { it.id in ongoingTransactions }
                .filter { it.rescheduleInfo == null }

            for (transaction in transactionsToDial) {
                dialUssdUseCase(transaction)
            }

        } catch (e: Exception) {
            Log.e(TAG, "DialPendingScheduledTransactionsUseCase", e)
        }
    }
}