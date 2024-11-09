package com.example.bingwahybrid.domain.services.interfaces

import com.example.bingwahybrid.domain.model.Customer
import com.example.bingwahybrid.domain.model.SmsMessage

interface CustomerService {
    suspend fun getOrCreateCustomer(message: SmsMessage): Customer
}