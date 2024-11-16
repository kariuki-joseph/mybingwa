package com.example.bingwahybrid.domain.usecase

import com.example.bingwahybrid.data.enums.TransactionStatus
import com.example.bingwahybrid.domain.model.Customer
import com.example.bingwahybrid.domain.model.Offer
import com.example.bingwahybrid.domain.model.SmsMessage
import com.example.bingwahybrid.domain.model.Transaction
import com.example.bingwahybrid.domain.repository.CustomerRepository
import com.example.bingwahybrid.domain.repository.TransactionRepository
import java.util.UUID
import javax.inject.Inject

class CreateSmsTransactionUseCase @Inject constructor(
    private val transactionRepository: TransactionRepository,
    private val customerRepository: CustomerRepository,
) {
    suspend operator fun invoke(customer: Customer, offer: Offer?, sms: SmsMessage): Transaction {
        val transaction = Transaction(
            id = UUID.randomUUID(),
            amount = offer?.price ?: sms.amount,
            time = System.currentTimeMillis(),
            mpesaMessage = sms.message,
            status = if (offer == null) TransactionStatus.UNMATCHED else TransactionStatus.PROCESSING,
            responseMessage = "",
            customer = customer,
            offer = offer,
        )
        transactionRepository.createTransaction(transaction)
        updateLastPurchaseTime(customer)
        return transaction
    }

    private suspend fun updateLastPurchaseTime(customer: Customer) {
        customerRepository.updateLastPurchaseTime(customer, System.currentTimeMillis())
    }
}
