package com.example.bingwahybrid.services

import com.example.bingwahybrid.data.enums.TransactionStatus
import com.example.bingwahybrid.data.models.CustomerEntity
import com.example.bingwahybrid.data.models.OfferEntity
import com.example.bingwahybrid.data.models.TransactionEntity
import com.example.bingwahybrid.data.models.MpesaMessage
import com.example.bingwahybrid.data.models.SmsMessage
import com.example.bingwahybrid.data.models.Transaction
import com.example.bingwahybrid.data.models.TransactionDetails
import com.example.bingwahybrid.data.models.TransactionUIModel
import com.example.bingwahybrid.data.models.UnmatchedTransactionEntity
import com.example.bingwahybrid.data.repository.CustomerRepository
import com.example.bingwahybrid.data.repository.OfferRepository
import com.example.bingwahybrid.data.repository.TransactionRepository
import com.example.bingwahybrid.exceptions.InvalidMessageFormatException
import com.example.bingwahybrid.exceptions.InvalidSenderException
import com.example.bingwahybrid.exceptions.InvalidSubscriptionId
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

class SmsProcessor @Inject constructor(
    private val customerRepository: CustomerRepository,
    private val offerRepository: OfferRepository,
    private val transactionRepository: TransactionRepository,
    private val smsListener: SmsListener
) {
    fun processMessage(message: String, sender: String, subscriptionId: Int) {
        try {
            validateInputs(sender, subscriptionId, message)

            val mpesaMessage = extractMessageDetails(message)
            CoroutineScope(Dispatchers.IO).launch {
                println("Processing message inside a coroutine: $message")
                handleTransaction(mpesaMessage)
            }
        } catch (e: InvalidMessageFormatException) {
            handleError("Invalid message format: ${e.message}")
        } catch (e: Exception) {
            handleError("An unexpected error occurred: ${e.message}")
        }
    }

    private suspend fun handleTransaction(sms: SmsMessage) {
        val customer = getOrCreateCustomer(sms)
        val offer = offerRepository.getOfferByPrice(sms.amount)
        val transaction = createTransaction( customer, offer, sms)
        val transactionDetails = createTransactionUIModel(customer, offer, transaction)
        smsListener.onMessageReceived(transactionDetails)

        saveTransaction(transaction)
    }

    private fun validateInputs(sender: String, subscriptionId: Int, message: String) {
        checkValidSender(sender)
        checkValidSubscriptionId(subscriptionId)
        checkValidMessage(message)
    }

    private fun extractMessageDetails(message: String): SmsMessage {
        val senderName = extractSenderName(message)
        val phoneNumber = extractPhoneNumber(message)
        val amount = extractAmount(message)
        return MpesaMessage(senderName, phoneNumber, amount, message)
    }

    private suspend fun getOrCreateCustomer(message: SmsMessage): CustomerEntity {
        return customerRepository.getCustomerById(message.senderPhone.hashCode()) ?: run {
            val newCustomer = CustomerEntity(
                id = message.senderPhone.hashCode(),
                name = message.senderName,
                phone = message.senderPhone
            )
            customerRepository.insertCustomer(newCustomer)
            newCustomer
        }
    }

    private fun createTransaction(customer: CustomerEntity, offer: OfferEntity?, sms: SmsMessage): Transaction {
        return if (offer != null) {
             TransactionEntity(
                customerId = customer.id,
                offerId = offer.id,
                time = System.currentTimeMillis(),
                mpesaMessage = sms.message,
                status = TransactionStatus.SUCCESS
            )
        } else {
            UnmatchedTransactionEntity(
                customerId = customer.id,
                amount = sms.amount,
                time = System.currentTimeMillis(),
                mpesaMessage = sms.message
            )
        }
    }

    private suspend fun saveTransaction(transaction: Transaction) {
        transactionRepository.insertTransaction(transaction)
    }

    private fun createTransactionUIModel(customer: CustomerEntity, offer: OfferEntity?, transaction: Transaction): TransactionDetails {
       return TransactionUIModel(
            transactionId = transaction.id,
            customerName = customer.name,
            offerName = offer?.name ?: "Invalid Offer",
            offerPrice = offer?.price ?: 0,
            status = transaction.status,
            time = transaction.time
        )
    }

    private fun extractSenderName(message: String): String {
        return extractWithRegex(message, "from (.+?) (\\d{10})", 1) ?: "Unknown"
    }

    private fun extractPhoneNumber(message: String): String {
        return extractWithRegex(message, "(\\d{10})", 0) ?: "Unknown"
    }

    private fun extractAmount(message: String): Int {
        return extractWithRegex(message, "Ksh(\\d+\\.\\d{2})", 1)?.toDouble()?.toInt() ?: 0
    }

    private fun extractWithRegex(message: String, pattern: String, group: Int): String? {
        val regex = pattern.toRegex()
        return regex.find(message)?.groups?.get(group)?.value
    }

    private fun checkValidMessage(message: String) {
        val regex = "\\w{10} Confirmed".toRegex()
        if (regex.find(message) == null) {
            throw InvalidMessageFormatException("Invalid message format: $message")
        }
    }

    private fun checkValidSender(sender: String) {
        if (sender.isEmpty()) {
            throw InvalidSenderException("Invalid sender: $sender")
        }
    }

    private fun checkValidSubscriptionId(subscriptionId: Int) {
        if (subscriptionId < 0) {
            throw InvalidSubscriptionId("Invalid subscription ID: $subscriptionId")
        }
    }

    private fun handleError(errorMessage: String) {
        println(errorMessage)
    }
}