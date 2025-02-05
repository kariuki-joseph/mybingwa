package com.example.bingwahybrid.domain.usecase

import android.util.Log
import com.example.bingwahybrid.domain.model.Customer
import com.example.bingwahybrid.domain.model.Transaction
import com.example.bingwahybrid.domain.repository.CustomerRepository
import com.example.bingwahybrid.domain.repository.TransactionRepository
import javax.inject.Inject

private const val TAG = "CreateTransactionUseCase"

class CreateTransactionUseCase @Inject constructor(
    private val transactionRepository: TransactionRepository,
    private val customerRepository: CustomerRepository,
) {
    suspend operator fun invoke(transaction: Transaction): Transaction {
        try {
            transactionRepository.createTransaction(transaction)
            updateLastPurchaseTime(transaction.customer)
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
