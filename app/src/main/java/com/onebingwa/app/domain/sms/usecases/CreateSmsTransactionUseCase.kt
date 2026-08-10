package com.onebingwa.app.domain.sms.usecases

import com.onebingwa.app.domain.enums.TransactionStatus
import com.onebingwa.app.domain.sms.enums.SmsType
import com.onebingwa.app.domain.enums.TransactionType
import com.onebingwa.app.domain.customers.model.Customer
import com.onebingwa.app.offers.domain.model.Offer
import com.onebingwa.app.domain.sms.model.SmsMessage
import com.onebingwa.app.domain.model.Transaction
import com.onebingwa.app.domain.portal.TransactionRelay
import com.onebingwa.app.domain.portal.events.TransactionEvent
import com.onebingwa.app.domain.customers.repository.CustomerRepository
import com.onebingwa.app.domain.transactions.repository.TransactionRepository
import com.onebingwa.app.domain.sms.utils.getSmsType
import java.util.UUID
import javax.inject.Inject

private const val TAG = "CreateSmsTransactionUseCase"
class CreateSmsTransactionUseCase @Inject constructor(
    private val transactionRepository: TransactionRepository,
    private val customerRepository: CustomerRepository,
    private val transactionRelay: TransactionRelay,
) {
    suspend operator fun invoke(customer: Customer, offer: Offer?, sms: SmsMessage): Transaction {
        try {
            val existingMpesaTransaction = transactionRepository.getTransactionByMpesaCode(sms.mpesaCode)
            if(existingMpesaTransaction != null ){
                throw Exception("Cannot process transaction. Existing transaction with same M-Pesa code exists")
            }

            val transactionType = when(val smsType  = getSmsType(sms.message)){
                SmsType.MPESA -> TransactionType.MPESA
                SmsType.TILL -> TransactionType.TILL
                SmsType.PAY_BILL -> TransactionType.PAY_BILL
                SmsType.SITE_LINK -> TransactionType.SITE_LINK
                else -> throw Exception("Cannot create transaction from sms type: ${smsType?.name}")
            }

            val transaction = Transaction(
                id = UUID.randomUUID(),
                mpesaCode = sms.mpesaCode,
                amount = offer?.price ?: sms.amount,
                time = sms.time,
                mpesaMessage = sms.message,
                status = if (offer == null) TransactionStatus.UNMATCHED else TransactionStatus.SCHEDULED,
                responseMessage = "",
                customer = customer,
                offer = offer,
                type = transactionType
            )
            transactionRepository.createTransaction(transaction)
            updateLastPurchaseTime(customer)

            val event = TransactionEvent.New(transaction)
            transactionRelay.send(event)
            return transaction
        } catch(e: Exception){
            throw e
        }

    }
    private suspend fun updateLastPurchaseTime(customer: Customer) {
        customerRepository.updateLastPurchaseTime(customer, System.currentTimeMillis())
    }
}
