package com.onebingwa.app.domain.transactions.usecases

import android.util.Log
import com.onebingwa.app.domain.customers.model.Customer
import com.onebingwa.app.domain.model.Transaction
import com.onebingwa.app.domain.transactions.repository.TransactionRepository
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