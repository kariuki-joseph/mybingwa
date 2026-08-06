package com.onebingwa.app.domain.statistics.usecase

import com.onebingwa.app.domain.customers.model.Customer
import com.onebingwa.app.domain.customers.repository.CustomerRepository
import javax.inject.Inject

class IncrementCustomerBalanceUseCase @Inject constructor(
    private val customerRepository: CustomerRepository
) {
    suspend operator fun invoke(customer: Customer, amount: Int) {
        customerRepository.incrementAccountBalance(customer, amount)
    }
}