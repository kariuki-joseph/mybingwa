package com.example.bingwahybrid.domain.services.interfaces

import com.example.bingwahybrid.data.model.Customer
import com.example.bingwahybrid.data.model.Offer
import com.example.bingwahybrid.data.model.SmsMessage
import com.example.bingwahybrid.data.model.Transaction

interface TransactionService {
    suspend fun createTransaction(customer: Customer, offer: Offer?, smsMessage: SmsMessage): Transaction
}