package com.onebingwa.app.transactions.domain.usecases

import android.util.Log
import com.onebingwa.app.domain.enums.TransactionStatus
import com.onebingwa.app.transactions.domain.repository.OngoingTransactionsRepository
import com.onebingwa.app.transactions.domain.repository.TransactionRepository
import com.onebingwa.app.transactions.engine.DialUssdUseCase
import javax.inject.Inject

private const val TAG = "DialSkippedTransactionsUseCase"

class DialSkippedTransactionsUseCase @Inject constructor(
    private val transactionRepository: TransactionRepository,
    private val ongoingTransactionsRepository: OngoingTransactionsRepository,
    private val dialUssdUseCase: DialUssdUseCase,
) {
    suspend operator fun invoke() {
        try {
            val ongoingTransactions = ongoingTransactionsRepository.all()

            val pendingTransactions = transactionRepository.getTransactionsByStatusWithinDays(
                status = TransactionStatus.SCHEDULED,
                days = 2,
            )

            val pendingProcessedTransactions =
                transactionRepository.getTransactionsByStatusWithinDays(
                    status = TransactionStatus.PROCESSING,
                    days = 2,
                )

            val transactionsToDial = pendingTransactions
                .filterNot { it.id in ongoingTransactions }
                .sortedBy { it.time }

            for (transaction in transactionsToDial) {
                dialUssdUseCase(transaction)
            }

            val rescheduledTransactions = transactionRepository
                .getTransactionsByStatusWithinDays(TransactionStatus.RESCHEDULED, days = 2)
                .filterNot { it.id in ongoingTransactions }

            for (transaction in rescheduledTransactions) {
                dialUssdUseCase(transaction)
            }

            for (transaction in pendingProcessedTransactions) {
                if (transaction.id !in ongoingTransactions) {
                    dialUssdUseCase(transaction)
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "DialSkippedTransactionsUseCase", e)
        }
    }
}
