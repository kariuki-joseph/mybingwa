package com.example.bingwahybrid.domain.usecase

import android.util.Log
import com.example.bingwahybrid.domain.enums.TransactionStatus
import com.example.bingwahybrid.domain.repository.TransactionRepository
import java.util.UUID
import javax.inject.Inject

private const val TAG = "DeleteTransactionUseCase"

class DeleteTransactionUseCase @Inject constructor(
    private val transactionRepository: TransactionRepository,
    private val decrementCustomerBalanceUseCase: DecrementCustomerBalanceUseCase,
) {
    suspend operator fun invoke(transactionId: UUID) {
        try {
            val transaction = transactionRepository.getTransactionById(transactionId)
                ?: throw Exception("Transaction seems to have already been deleted")

            transactionRepository.deleteTransaction(transactionId)
            val transactionStatus = transaction.status
            if (transactionStatus == TransactionStatus.FAILED || transactionStatus == TransactionStatus.UNMATCHED) {
                val amount =
                    if (transactionStatus == TransactionStatus.UNMATCHED) transaction.amount else transaction.offer?.price
                        ?: 0
                decrementCustomerBalanceUseCase(transaction.customer, amount)
            }

        } catch (e: Exception) {
            Log.e(TAG, e.message.toString())
            throw e
        }
    }
}