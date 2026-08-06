package com.onebingwa.app.domain.customers.usecases

import com.onebingwa.app.domain.customers.model.Customer
import com.onebingwa.app.domain.model.Transaction
import com.onebingwa.app.domain.transactions.repository.TransactionRepository
import javax.inject.Inject

class GetTransactionsForCustomerUseCase @Inject constructor(
   private val transactionRepository: TransactionRepository
) {
    suspend operator fun invoke(customer: Customer): List<Transaction>{
        return transactionRepository.getTransactionsForCustomer(customer)
    }
}