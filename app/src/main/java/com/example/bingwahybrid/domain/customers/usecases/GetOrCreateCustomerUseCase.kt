package com.example.bingwahybrid.domain.customers.usecases

import com.example.bingwahybrid.domain.customers.exceptions.UnmaskNumberException
import com.example.bingwahybrid.domain.customers.model.Customer
import com.example.bingwahybrid.domain.customers.repository.CustomerRepository
import com.example.bingwahybrid.domain.utils.formatPhoneToTenDigits
import java.util.UUID
import javax.inject.Inject

class GetOrCreateCustomerUseCase @Inject constructor(
    private val customerRepository: CustomerRepository,
) {
    suspend operator fun invoke(phone: String, name: String): Customer {
        val formattedPhone = formatPhoneToTenDigits(phone)

        if (isNumberMasked(formattedPhone)) {
            val phoneMask = formattedPhone.replace("*", "%")
            val parts = name.trim().split(" ")
            val firstName = parts.first()
            val lastName = parts.last()
            val namePattern = "$firstName % $lastName"
            val exactName = "$firstName $lastName"

            val maskedCustomer = customerRepository.findMaskedCustomer(
                phoneMask = phoneMask,
                namePattern = namePattern,
                exactName = exactName
            )

            return maskedCustomer ?: throw UnmaskNumberException()
        }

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

    private fun isNumberMasked(phone: String): Boolean {
        return '*' in phone
    }
}