package com.onebingwa.app.transactions.domain.usecases

import android.util.Log
import com.onebingwa.app.transactions.domain.model.Transaction
import com.onebingwa.app.transactions.domain.repository.TransactionRepository
import javax.inject.Inject

private const val TAG = "CreateTransactionUseCase"

class CreateTransactionUseCase @Inject constructor(
    private val transactionRepository: TransactionRepository,
) {
    suspend operator fun invoke(transaction: Transaction): Transaction {
        try {
            transactionRepository.createTransaction(transaction)
            return transaction
        } catch (e: Exception) {
            Log.e(TAG, e.message, e)
            throw e
        }
    }
}
