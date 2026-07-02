package com.example.bingwahybrid.domain.transactions.usecases

import android.util.Log
import com.example.bingwahybrid.domain.customers.model.Customer
import com.example.bingwahybrid.domain.model.Transaction
import com.example.bingwahybrid.domain.customers.repository.CustomerRepository
import com.example.bingwahybrid.domain.transactions.repository.TransactionRepository
import com.example.bingwahybrid.domain.portal.TransactionRelay
import com.example.bingwahybrid.domain.portal.events.TransactionEvent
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
