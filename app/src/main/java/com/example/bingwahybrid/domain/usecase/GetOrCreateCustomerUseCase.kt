package com.example.bingwahybrid.domain.usecase

import com.example.bingwahybrid.domain.model.Customer
import com.example.bingwahybrid.domain.repository.CustomerRepository
import com.example.bingwahybrid.domain.utils.formatPhoneToTenDigits
import java.util.UUID
import javax.inject.Inject

class GetOrCreateCustomerUseCase @Inject constructor(
    private val customerRepository: CustomerRepository,
) {
    suspend operator fun invoke(phone: String, name: String): Customer {
        val formattedPhone = formatPhoneToTenDigits(phone)

        if (customerRepository.isCustomerRegistered(formattedPhone)) {
            val existingCustomer = customerRepository.getCustomerByPhone(formattedPhone)

            if (existingCustomer.stableId == null) {
                val updatedWithStableId = existingCustomer.copy(stableId = UUID.randomUUID())
                customerRepository.updateCustomerInfo(updatedWithStableId)
                return updatedWithStableId
            }

            if (existingCustomer.name == existingCustomer.phone && name != formattedPhone) {
                val updatedCustomer = existingCustomer.copy(name = name)
                customerRepository.updateCustomerInfo(updatedCustomer)
                return updatedCustomer
            }

            return existingCustomer
        }

        val newCustomer = Customer(
            id = formattedPhone.hashCode(),
            stableId = UUID.randomUUID(),
            name = name,
            phone = formattedPhone
        )
        customerRepository.insertCustomer(newCustomer)
        return newCustomer
    }
}