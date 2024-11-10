package com.example.bingwahybrid.domain.usecase

import com.example.bingwahybrid.domain.model.Customer
import com.example.bingwahybrid.domain.repository.CustomerRepository
import javax.inject.Inject

class CustomerBalanceUseCase @Inject constructor(
    private val customerRepository: CustomerRepository,
) {
    suspend fun incrementBalance(customer: Customer, amount: Int) {
        customerRepository.incrementAccountBalance(customer, amount)
    }

    suspend fun decrementBalance(customer: Customer, amount: Int) {
        customerRepository.decrementAccountBalance(customer, amount)
    }
}