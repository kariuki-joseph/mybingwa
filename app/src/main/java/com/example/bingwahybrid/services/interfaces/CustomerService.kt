package com.example.bingwahybrid.services.interfaces

import com.example.bingwahybrid.data.models.Customer
import com.example.bingwahybrid.data.models.SmsMessage

interface CustomerService {
    suspend fun getOrCreateCustomer(message: SmsMessage): Customer
}