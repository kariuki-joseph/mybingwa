package com.example.bingwahybrid.services

import com.example.bingwahybrid.data.enums.TransactionStatus
import com.example.bingwahybrid.data.models.CustomerEntity
import com.example.bingwahybrid.data.models.MpesaMessage
import com.example.bingwahybrid.data.models.Offer
import com.example.bingwahybrid.data.models.SmsMessage
import com.example.bingwahybrid.data.models.Transaction
import com.example.bingwahybrid.data.models.TransactionDetails
import com.example.bingwahybrid.data.models.TransactionDetailsImpl
import com.example.bingwahybrid.data.models.TransactionEntity
import com.example.bingwahybrid.data.repository.CustomerRepository
import com.example.bingwahybrid.data.repository.OfferRepository
import com.example.bingwahybrid.data.repository.TransactionRepository
import com.example.bingwahybrid.exceptions.InvalidMessageFormatException
import com.example.bingwahybrid.exceptions.InvalidSenderException
import com.example.bingwahybrid.exceptions.InvalidSubscriptionId
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

class SmsProcessor @Inject constructor(
    private val customerRepository: CustomerRepository,
    private val offerRepository: OfferRepository,
    private val transactionRepository: TransactionRepository,
    private val smsListener: SmsListener,
    private val ussdInterface: UssdInterface,
) {
    fun processMessage(message: String, sender: String, subscriptionId: Int) {
        try {
            validateInputs(sender, subscriptionId, message)

            val mpesaMessage: SmsMessage = extractMessageDetails(message)
            CoroutineScope(Dispatchers.IO).launch {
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
        val transaction = createTransaction(customer, offer, sms)
        val transactionDetails = createTransactionDetails(customer, offer, transaction)
        smsListener.onMessageReceived(transactionDetails)
        if (offer != null) {
            // Schedule the work in a work manager
            ussdInterface.dialUssd(offer.ussdCode, sms.senderPhone, sms.amount, transaction.id)
        }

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

    private fun createTransaction(customer: CustomerEntity, offer: Offer?, sms: SmsMessage): Transaction {
        return TransactionEntity(
            id= UUID.randomUUID(),
            customerId = customer.id,
            offerId = offer?.id,
            amount = sms.amount,
            time = System.currentTimeMillis(),
            mpesaMessage = sms.message,
            status = if(offer == null) TransactionStatus.UNMATCHED else TransactionStatus.PROCESSING,
        )
    }

    private suspend fun saveTransaction(transaction: Transaction) {
        print("Saving transaction with TransactionId: ${transaction.id}")
        transactionRepository.insertTransaction(transaction)
    }

    private fun createTransactionDetails(customer: CustomerEntity, offer: Offer?, transaction: Transaction): TransactionDetails {
       return TransactionDetailsImpl(
            transactionId = transaction.id,
            customerName = customer.name,
            offerName = offer?.name ?: "Invalid Offer",
            price = offer?.price ?: transaction.amount,
            responseMessage = transaction.responseMessage,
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
        val regex = "\\w{10} Confirmed.You have received".toRegex()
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