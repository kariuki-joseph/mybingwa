package com.example.bingwahybrid.domain.services.interfaces

import com.example.bingwahybrid.data.model.Customer
import com.example.bingwahybrid.data.model.SmsMessage

interface CustomerService {
    suspend fun getOrCreateCustomer(message: SmsMessage): Customer
}