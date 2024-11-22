package com.example.bingwahybrid.domain.usecase

import com.example.bingwahybrid.domain.model.Customer
import com.example.bingwahybrid.domain.repository.CustomerRepository
import javax.inject.Inject

class GetOrCreateCustomerUseCase @Inject constructor(
    private val customerRepository: CustomerRepository,
) {
    suspend operator fun invoke(phone: String, name: String): Customer {
        if (customerRepository.isCustomerRegistered(phone)) {
            return customerRepository.getCustomerByPhone(phone)
        }
        val newCustomer = Customer(
            id = phone.hashCode(),
            name = name,
            phone = phone
        )
        customerRepository.insertCustomer(newCustomer)
        return newCustomer
    }
}