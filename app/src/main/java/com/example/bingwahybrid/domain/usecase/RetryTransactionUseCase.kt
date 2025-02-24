package com.example.bingwahybrid.domain.usecase

import android.util.Log
import com.example.bingwahybrid.domain.enums.TransactionStatus
import com.example.bingwahybrid.domain.model.Transaction
import javax.inject.Inject

private const val TAG = "RetryTransactionUseCase"

class RetryTransactionUseCase @Inject constructor(
    private val updateTransactionFieldsUseCase: UpdateTransactionFieldsUseCase,
    private val dialUssdUseCase: DialUssdUseCase,
) {
    suspend operator fun invoke(transaction: Transaction) {
        try {
            if (transaction.offer == null) {
                throw Exception("Offer is empty. Could not retry transaction")
            }
            updateTransactionFieldsUseCase(
                transaction.id,
                transactionStatus = TransactionStatus.SCHEDULED
            )
            dialUssdUseCase(transaction)
        } catch (e: Exception) {
            Log.e(TAG, e.message.toString())
            throw e
        }
    }
}