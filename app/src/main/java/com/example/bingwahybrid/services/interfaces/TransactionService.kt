package com.example.bingwahybrid.services.interfaces

import com.example.bingwahybrid.data.models.Customer
import com.example.bingwahybrid.data.models.Offer
import com.example.bingwahybrid.data.models.SmsMessage
import com.example.bingwahybrid.data.models.Transaction

interface TransactionService {
    suspend fun createTransaction(customer: Customer, offer: Offer?, smsMessage: SmsMessage): Transaction
}