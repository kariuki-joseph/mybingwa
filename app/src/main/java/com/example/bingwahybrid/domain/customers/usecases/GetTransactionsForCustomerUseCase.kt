package com.example.bingwahybrid.domain.customers.usecases

import com.example.bingwahybrid.domain.customers.model.Customer
import com.example.bingwahybrid.domain.model.Transaction
import com.example.bingwahybrid.domain.transactions.repository.TransactionRepository
import javax.inject.Inject

class GetTransactionsForCustomerUseCase @Inject constructor(
   private val transactionRepository: TransactionRepository
) {
    suspend operator fun invoke(customer: Customer): List<Transaction>{
        return transactionRepository.getTransactionsForCustomer(customer)
    }
}