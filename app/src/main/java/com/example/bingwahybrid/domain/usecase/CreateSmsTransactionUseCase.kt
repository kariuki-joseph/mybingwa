package com.example.bingwahybrid.domain.usecase

import android.util.Log
import com.example.bingwahybrid.domain.enums.TransactionStatus
import com.example.bingwahybrid.domain.enums.SmsType
import com.example.bingwahybrid.domain.enums.TransactionType
import com.example.bingwahybrid.domain.model.Customer
import com.example.bingwahybrid.domain.model.Offer
import com.example.bingwahybrid.domain.model.SmsMessage
import com.example.bingwahybrid.domain.model.Transaction
import com.example.bingwahybrid.domain.repository.CustomerRepository
import com.example.bingwahybrid.domain.repository.TransactionRepository
import com.example.bingwahybrid.domain.utils.getSmsType
import java.util.UUID
import javax.inject.Inject

private const val TAG = "CreateSmsTransactionUseCase"
class CreateSmsTransactionUseCase @Inject constructor(
    private val transactionRepository: TransactionRepository,
    private val customerRepository: CustomerRepository,
) {
    suspend operator fun invoke(customer: Customer, offer: Offer?, sms: SmsMessage): Transaction {
        try {
            val existingMpesaTransaction = transactionRepository.getTransactionByMpesaCode(sms.mpesaCode)
            if(existingMpesaTransaction != null ){
                throw Exception("Cannot process transaction. Existing transaction with same M-Pesa code exists")
            }

            val smsType  = getSmsType(sms.message)
            val transactionType = when(smsType){
                SmsType.MPESA -> TransactionType.MPESA
                SmsType.TILL -> TransactionType.TILL
                SmsType.SITE_LINK -> TransactionType.SITE_LINK
                SmsType.RECOMMENDATION_TIMEOUT -> TransactionType.TILL
                SmsType.RECOMMENDATION_EXPIRED -> TransactionType.TILL
                SmsType.AIRTIME_BALANCE -> throw Exception("Cannot create airtime balance transaction")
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
            return transaction
        } catch(e: Exception){
            Log.e(TAG, e.message, e)
            throw e
        }

    }

    private suspend fun updateLastPurchaseTime(customer: Customer) {
        customerRepository.updateLastPurchaseTime(customer, System.currentTimeMillis())
    }
}
