package com.example.bingwahybrid.domain.services

import com.example.bingwahybrid.data.model.SmsMessage
import com.example.bingwahybrid.data.repository.OfferRepository
import com.example.bingwahybrid.domain.exception.InvalidMessageFormatException
import com.example.bingwahybrid.domain.services.interfaces.CustomerService
import com.example.bingwahybrid.domain.services.interfaces.MessageExtractor
import com.example.bingwahybrid.domain.services.interfaces.MessageValidator
import com.example.bingwahybrid.domain.services.interfaces.TransactionService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

class SmsProcessor @Inject constructor(
    private val messageValidator: MessageValidator,
    private val messageExtractor: MessageExtractor,
    private val customerService: CustomerService,
    private val transactionService: TransactionService,
    private val offerRepository: OfferRepository,
    private val ussdInterface: UssdInterface,
) {
    fun processMessage(message: String, sender: String, subscriptionId: Int) {
        try {
            messageValidator.validate(sender, subscriptionId, message)
            val smsMessage = messageExtractor.extractDetails(message)
            CoroutineScope(Dispatchers.IO).launch {
                handleTransaction(smsMessage)
            }
        } catch (e: InvalidMessageFormatException) {
            handleError("Invalid message format: ${e.message}")
        } catch (e: Exception) {
            handleError("An unexpected error occurred: ${e.message}")
        }
    }

    private suspend fun handleTransaction(sms: SmsMessage) {
        val customer = customerService.getOrCreateCustomer(sms)
        val offer = offerRepository.getOfferByPrice(sms.amount)
        val transaction = transactionService.createTransaction(customer, offer, sms)
        if (offer != null) {
            ussdInterface.dialUssd(offer.ussdCode, sms.senderPhone, transaction.id)
        }
    }

    private fun handleError(errorMessage: String) {
        println(errorMessage)
    }
}