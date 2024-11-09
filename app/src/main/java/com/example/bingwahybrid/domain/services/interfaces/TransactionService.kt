package com.example.bingwahybrid.domain.services.interfaces

import com.example.bingwahybrid.domain.model.Customer
import com.example.bingwahybrid.domain.model.Offer
import com.example.bingwahybrid.domain.model.SmsMessage
import com.example.bingwahybrid.domain.model.Transaction

interface TransactionService {
    suspend fun createTransaction(customer: Customer, offer: Offer?, smsMessage: SmsMessage): Transaction
}