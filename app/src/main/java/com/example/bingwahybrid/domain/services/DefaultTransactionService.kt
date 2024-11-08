package com.example.bingwahybrid.domain.services

import com.example.bingwahybrid.data.enums.TransactionStatus
import com.example.bingwahybrid.data.model.Customer
import com.example.bingwahybrid.data.model.Offer
import com.example.bingwahybrid.data.model.SmsMessage
import com.example.bingwahybrid.data.model.Transaction
import com.example.bingwahybrid.data.local.entity.TransactionEntity
import com.example.bingwahybrid.data.repository.TransactionRepository
import com.example.bingwahybrid.domain.services.interfaces.TransactionService
import java.util.UUID
import javax.inject.Inject

class DefaultTransactionService @Inject constructor(
    private val transactionRepository: TransactionRepository
) : TransactionService {
    override suspend fun createTransaction(customer: Customer, offer: Offer?, smsMessage: SmsMessage): Transaction {
        val transaction = TransactionEntity(
            id = UUID.randomUUID(),
            customerId = customer.id,
            offerId = offer?.id,
            amount = smsMessage.amount,
            time = System.currentTimeMillis(),
            mpesaMessage = smsMessage.message,
            status = if (offer == null) TransactionStatus.UNMATCHED else TransactionStatus.PROCESSING,
        )
        transactionRepository.addTransaction(transaction)
        return transaction
    }
}