package com.example.bingwahybrid.domain.usecase

import android.util.Log
import com.example.bingwahybrid.domain.enums.TransactionStatus
import com.example.bingwahybrid.domain.model.Transaction
import javax.inject.Inject

private const val TAG = "RetryTransactionUseCase"

class RetryTransactionUseCase @Inject constructor(
    private val formatUssdUseCase: FormatUssdUseCase,
    private val updateTransactionStatusUseCase: UpdateTransactionStatusUseCase,
    private val decrementCustomerBalanceUseCase: DecrementCustomerBalanceUseCase,
    private val dialUssdUseCase: DialUssdUseCase,
) {
    suspend operator fun invoke(transaction: Transaction) {
        try {
            if (transaction.offer == null) {
                throw Exception("Offer is empty. Could not retry transaction")
            }

            val ussdCode =
                formatUssdUseCase(transaction.offer.ussdCode, transaction.customer.phone)
            updateTransactionStatusUseCase(transaction.id, TransactionStatus.SCHEDULED)
            decrementCustomerBalanceUseCase(transaction.customer, transaction.offer.price)
            dialUssdUseCase(ussdCode, transaction.id.toString())
        } catch (e: Exception) {
            Log.e(TAG, e.message.toString())
            throw e
        }
    }
}