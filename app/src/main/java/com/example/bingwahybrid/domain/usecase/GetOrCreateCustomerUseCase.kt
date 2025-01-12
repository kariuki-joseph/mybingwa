package com.example.bingwahybrid.domain.usecase

import com.example.bingwahybrid.domain.model.Customer
import com.example.bingwahybrid.domain.repository.CustomerRepository
import javax.inject.Inject

class GetOrCreateCustomerUseCase @Inject constructor(
    private val customerRepository: CustomerRepository,
) {
    suspend operator fun invoke(phone: String, name: String): Customer {
        val formattedPhone = formatPhoneToTenDigits(phone)

        if (customerRepository.isCustomerRegistered(formattedPhone)) {
            return customerRepository.getCustomerByPhone(formattedPhone)
        }
        val newCustomer = Customer(
            id = formattedPhone.hashCode(),
            name = name,
            phone = formattedPhone
        )
        customerRepository.insertCustomer(newCustomer)
        return newCustomer
    }

    private fun formatPhoneToTenDigits(phone: String): String {
        val lastNineDigits = phone.takeLast(9)
        return "0$lastNineDigits"
    }
}