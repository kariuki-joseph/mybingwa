package com.example.bingwahybrid.domain.usecase

import com.example.bingwahybrid.domain.model.Customer
import com.example.bingwahybrid.domain.model.SmsMessage
import com.example.bingwahybrid.domain.repository.CustomerRepository
import javax.inject.Inject

class GetOrCreateCustomerUseCase @Inject constructor(
    private val customerRepository: CustomerRepository,
) {
    suspend operator fun invoke(sms: SmsMessage): Customer {
        if (customerRepository.isCustomerRegistered(sms.senderPhone)) {
            return customerRepository.getCustomerByPhone(sms.senderPhone)
        }
        val newCustomer = Customer(
            id = sms.senderPhone.hashCode(),
            name = sms.senderName,
            phone = sms.senderPhone
        )
        customerRepository.insertCustomer(newCustomer)
        return newCustomer
    }
}