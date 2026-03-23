package com.example.bingwahybrid.domain.transactions.usecase

import com.example.bingwahybrid.domain.customers.model.Customer
import com.example.bingwahybrid.domain.model.Transaction
import com.example.bingwahybrid.domain.repository.TransactionRepository
import javax.inject.Inject

class GetLastBingwaTransactionForCustomerUseCase @Inject constructor(
    private val transactionRepository: TransactionRepository
) {
    suspend operator fun invoke(customer: Customer): Transaction? {
        try {
            return transactionRepository.getLastBingwaTransactionForCustomer(customer)
        } catch (e: Exception) {
            throw e
        }
    }
}