package com.onebingwa.app.domain.customers.usecases

import com.onebingwa.app.domain.customers.model.Customer
import com.onebingwa.app.domain.customers.repository.CustomerRepository
import javax.inject.Inject

class GetCustomerBalanceUseCase @Inject constructor(
    private val customerRepository: CustomerRepository
) {
    suspend operator fun invoke(customer: Customer): Int {
        return customerRepository.getCustomerById(customer.id).accountBalance
    }
}