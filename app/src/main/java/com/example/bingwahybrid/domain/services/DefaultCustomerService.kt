package com.example.bingwahybrid.domain.services

import com.example.bingwahybrid.domain.model.Customer
import com.example.bingwahybrid.data.local.entity.CustomerEntity
import com.example.bingwahybrid.data.mappers.toDomain
import com.example.bingwahybrid.domain.model.SmsMessage
import com.example.bingwahybrid.domain.repository.CustomerRepository
import com.example.bingwahybrid.domain.services.interfaces.CustomerService
import javax.inject.Inject

class DefaultCustomerService @Inject constructor(
    private val customerRepository: CustomerRepository,
) : CustomerService {
    override suspend fun getOrCreateCustomer(message: SmsMessage): Customer {
        return customerRepository.getCustomerById(message.senderPhone.hashCode()) ?: run {
            val newCustomer = Customer(
                id = message.senderPhone.hashCode(),
                name = message.senderName,
                phone = message.senderPhone
            )
            customerRepository.insertCustomer(newCustomer)
            newCustomer
        }
    }
}