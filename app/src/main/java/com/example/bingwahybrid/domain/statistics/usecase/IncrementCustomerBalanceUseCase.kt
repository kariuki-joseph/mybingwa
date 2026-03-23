package com.example.bingwahybrid.domain.statistics.usecase

import com.example.bingwahybrid.domain.customers.model.Customer
import com.example.bingwahybrid.domain.customers.repository.CustomerRepository
import javax.inject.Inject

class IncrementCustomerBalanceUseCase @Inject constructor(
    private val customerRepository: CustomerRepository
) {
    suspend operator fun invoke(customer: Customer, amount: Int) {
        customerRepository.incrementAccountBalance(customer, amount)
    }
}