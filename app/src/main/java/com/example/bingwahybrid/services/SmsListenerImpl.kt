package com.example.bingwahybrid.services

import com.example.bingwahybrid.data.enums.TransactionStatus
import com.example.bingwahybrid.data.models.Customer
import com.example.bingwahybrid.data.models.Transaction
import com.example.bingwahybrid.data.models.UnmatchedTransaction
import com.example.bingwahybrid.data.repository.CustomerRepository
import com.example.bingwahybrid.data.repository.OfferRepository
import com.example.bingwahybrid.data.repository.UnmatchedTransactionRepository
import com.example.bingwahybrid.exceptions.InvalidMessageFormatException
import com.example.bingwahybrid.ui.viewmodel.HomeViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

class SmsListenerImpl @Inject constructor(
    private val customerRepository: CustomerRepository,
    private val offerRepository: OfferRepository,
    private val unmatchedTransactionRepository: UnmatchedTransactionRepository,
) : SmsListener {

    private var viewModel: HomeViewModel? = null

    fun setViewModel(viewModel: HomeViewModel) {
        this.viewModel = viewModel
    }

    override fun onMessageReceived(message: String, sender: String, subscriptionId: Int) {
        // print to the console
        println("Message received: $message")
        processMessage(message)
    }

    private fun processMessage(messageBody: String) {
        try {
            checkValidMessage(messageBody)

            val senderName = extractSenderName(messageBody)
            val phoneNumber = extractPhoneNumber(messageBody)
            val amount = extractAmount(messageBody)

            CoroutineScope(Dispatchers.IO).launch {
                var customer = customerRepository.getCustomerById(phoneNumber.hashCode())
                if (customer == null) {
                    customer = Customer(id = phoneNumber.hashCode(), name = senderName, phone = phoneNumber)
                    customerRepository.insertCustomer(customer)
                }

                val offer = offerRepository.getOfferByPrice(amount)
                if (offer == null) {
                    val unmatchedTransaction = UnmatchedTransaction(
                        customerId = customer.id,
                        amount = amount,
                        time = System.currentTimeMillis().toString(),
                        mpesaMessage = messageBody
                    )
                    unmatchedTransactionRepository.insertUnmatchedTransaction(unmatchedTransaction)
                    return@launch
                }

                val transaction = Transaction(
                    id = System.currentTimeMillis().toInt(),
                    customerId = customer.id,
                    offerId = offer.id,
                    time = System.currentTimeMillis().toString(),
                    mpesaMessage = messageBody,
                    status = TransactionStatus.SUCCESS
                )
                viewModel?.addTransaction(transaction)
            }
        } catch (e: InvalidMessageFormatException) {
            println("Error: ${e.message}")
        } catch (e: Exception) {
            println("An unexpected error occurred: ${e.message}")
        }
    }

    private fun extractSenderName(messageBody: String): String {
        val regex = "from (.+?) \\d{10}".toRegex()
        val matchResult = regex.find(messageBody)
        return matchResult?.groups?.get(1)?.value ?: "Unknown"
    }

    private fun extractPhoneNumber(messageBody: String): String {
        val regex = "\\d{10}".toRegex()
        val matchResult = regex.find(messageBody)
        return matchResult?.value ?: "Unknown"
    }

    private fun extractAmount(messageBody: String): Int {
        val regex = "Ksh(\\d+\\.\\d{2})".toRegex()
        val matchResult = regex.find(messageBody)
        return matchResult?.groups?.get(1)?.value?.toDouble()?.toInt() ?: 0
    }

    @Throws(InvalidMessageFormatException::class)
    private fun checkValidMessage(messageBody: String) {
        val regex = "\\w{10} Confirmed".toRegex()
        regex.find(messageBody)
            ?: throw InvalidMessageFormatException("Invalid message format: $messageBody")
    }
}