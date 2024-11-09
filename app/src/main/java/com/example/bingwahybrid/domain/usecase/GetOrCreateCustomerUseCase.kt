package com.example.bingwahybrid.domain.usecase

import com.example.bingwahybrid.domain.model.Customer
import com.example.bingwahybrid.domain.model.SmsMessage
import com.example.bingwahybrid.domain.services.interfaces.CustomerService
import javax.inject.Inject

class GetOrCreateCustomerUseCase @Inject constructor(
    private val customerService: CustomerService
) {
    suspend operator fun invoke(sms: SmsMessage): Customer {
        return customerService.getOrCreateCustomer(sms)
    }
}