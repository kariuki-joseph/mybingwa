package com.example.bingwahybrid.domain.transactions.usecases

import android.util.Log
import com.example.bingwahybrid.domain.transactions.engine.DialUssdUseCase
import com.example.bingwahybrid.domain.enums.TransactionStatus
import com.example.bingwahybrid.domain.transactions.repository.OngoingTransactionsRepository
import com.example.bingwahybrid.domain.transactions.repository.TransactionRepository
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
                days = 2
            )

            val pendingProcessedTransactions =
                transactionRepository.getTransactionsByStatusWithinDays(
                    status = TransactionStatus.PROCESSING,
                    days = 2
                )

            val transactionsToDial = pendingTransactions
                .filterNot { it.id in ongoingTransactions }
                .filter { it.rescheduleInfo == null }
                .sortedBy { it.time } // Sort by scheduled time to ensure earlier transactions are processed first

            for (transaction in transactionsToDial) {
                dialUssdUseCase(transaction)
            }

            val rescheduledTransactions = transactionRepository
                .getTransactionsByStatusWithinDays(TransactionStatus.RESCHEDULED, days = 2)
                .filterNot { it.id in ongoingTransactions }
                .filter { it.rescheduleInfo != null }

            for (transaction in rescheduledTransactions) {
                dialUssdUseCase(transaction, transaction.rescheduleInfo!!.time)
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