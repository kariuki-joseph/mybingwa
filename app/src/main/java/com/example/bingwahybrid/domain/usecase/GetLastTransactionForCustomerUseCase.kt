package com.example.bingwahybrid.domain.usecase

import android.util.Log
import com.example.bingwahybrid.domain.customers.model.Customer
import com.example.bingwahybrid.domain.model.Transaction
import com.example.bingwahybrid.domain.repository.TransactionRepository
import javax.inject.Inject

private const val TAG = "GetLastTransactionForCustomerUseCase"

class GetLastTransactionForCustomerUseCase @Inject constructor(
    private val transactionRepository: TransactionRepository,
) {
    suspend operator fun invoke(customer: Customer): Transaction? {
        try {
            return transactionRepository.getLastTransactionForCustomer(customer)
        } catch (e: Exception) {
            Log.e(TAG, e.message, e)
            throw e
        }
    }
}