package com.example.bingwahybrid.domain.usecase

import com.example.bingwahybrid.domain.model.Customer
import com.example.bingwahybrid.domain.model.Offer
import com.example.bingwahybrid.domain.model.SmsMessage
import com.example.bingwahybrid.domain.model.Transaction
import com.example.bingwahybrid.domain.services.interfaces.TransactionService
import javax.inject.Inject

class CreateTransactionUseCase @Inject constructor(
    private val transactionService: TransactionService,
) {
    suspend operator fun invoke(customer: Customer, offer: Offer?, sms: SmsMessage): Transaction {
        return transactionService.createTransaction(customer, offer, sms)
    }
}