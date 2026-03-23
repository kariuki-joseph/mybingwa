package com.example.bingwahybrid.domain.customers.usecases

import com.example.bingwahybrid.domain.customers.model.Customer
import com.example.bingwahybrid.domain.customers.repository.CustomerRepository
import javax.inject.Inject

class DecrementCustomerBalanceUseCase @Inject constructor(
    private val customerRepository: CustomerRepository
) {
    suspend operator fun invoke(customer: Customer, amount: Int) {
        customerRepository.decrementAccountBalance(customer, amount)
    }
}