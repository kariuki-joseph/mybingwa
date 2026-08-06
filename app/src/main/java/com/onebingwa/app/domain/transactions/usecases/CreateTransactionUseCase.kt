package com.onebingwa.app.domain.transactions.usecases

import android.util.Log
import com.onebingwa.app.domain.customers.model.Customer
import com.onebingwa.app.domain.model.Transaction
import com.onebingwa.app.domain.customers.repository.CustomerRepository
import com.onebingwa.app.domain.transactions.repository.TransactionRepository
import com.onebingwa.app.domain.portal.TransactionRelay
import com.onebingwa.app.domain.portal.events.TransactionEvent
import javax.inject.Inject

private const val TAG = "CreateTransactionUseCase"

class CreateTransactionUseCase @Inject constructor(
    private val transactionRepository: TransactionRepository,
    private val customerRepository: CustomerRepository,
    private val transactionRelay: TransactionRelay
) {
    suspend operator fun invoke(transaction: Transaction): Transaction {
        try {
            transactionRepository.createTransaction(transaction)
            updateLastPurchaseTime(transaction.customer)

            val event = TransactionEvent.New(transaction)
            transactionRelay.send(event)
            return transaction
        } catch (e: Exception) {
            Log.e(TAG, e.message, e)
            throw e
        }
    }

    private suspend fun updateLastPurchaseTime(customer: Customer) {
        try {
            customerRepository.updateLastPurchaseTime(customer, System.currentTimeMillis())
        } catch (e: Exception) {
            Log.e(TAG, e.message, e)
            throw e
        }
    }
}
