package com.example.bingwahybrid.domain.usecase.customer

import android.util.Log
import com.example.bingwahybrid.domain.customers.model.Customer
import com.example.bingwahybrid.domain.customers.repository.CustomerRepository
import com.example.bingwahybrid.domain.transactions.repository.TransactionRepository
import javax.inject.Inject

private const val TAG = "DeleteCustomerUseCase"
class DeleteCustomerUseCase @Inject constructor (
    private val customerRepository: CustomerRepository,
    private val transactionRepository: TransactionRepository
) {
    suspend operator fun invoke(customer: Customer){
        try {
        transactionRepository.deleteTransactionsForCustomer(customer)
            customerRepository.deleteCustomer(customer)
        }catch(e: Exception){
            Log.e(TAG, e.message.toString())
            e.printStackTrace()
            throw e
        }
    }
}