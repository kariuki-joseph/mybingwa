package com.example.bingwahybrid.infrastructure.engagebot.handlers

import android.util.Log
import com.example.bingwahybrid.domain.engagebot.eventhandler.OnAlternativeEngageNumber
import com.example.bingwahybrid.domain.engagebot.repository.EngageBotRepository
import com.example.bingwahybrid.domain.engine.DialUssdUseCase
import com.example.bingwahybrid.domain.model.AutoReplyPlaceHolder
import com.example.bingwahybrid.domain.repository.TransactionRepository
import com.example.bingwahybrid.domain.usecase.GetOrCreateCustomerUseCase
import com.example.bingwahybrid.domain.usecase.RetryTransactionUseCase
import com.example.bingwahybrid.domain.usecase.SendSmsUseCase
import com.example.bingwahybrid.domain.utils.formatPhoneToTenDigits
import java.util.UUID
import javax.inject.Inject

private const val TAG = "ProcessAlternativeNumberHandler"

class ProcessOnAlternativeEngageNumber @Inject constructor(
    private val transactionRepository: TransactionRepository,
    private val engageBotRepository: EngageBotRepository,
    private val sendSmsUseCase: SendSmsUseCase,
    private val retryTransactionUseCase: RetryTransactionUseCase,
    private val getOrCreateCustomerUseCase: GetOrCreateCustomerUseCase,
) : OnAlternativeEngageNumber {
    override suspend fun onAlternativeNumberReceived(
        transactionId: UUID,
        alternativeNumber: String
    ) {
        try {
            val originalTransaction = transactionRepository.getTransactionById(transactionId) ?: return
            val originalCustomer = originalTransaction.customer

            val formattedAlternativeNumber = formatPhoneToTenDigits(alternativeNumber)
            val alternativeCustomer = getOrCreateCustomerUseCase(formattedAlternativeNumber, formattedAlternativeNumber)

            val engageBot = engageBotRepository.getEngageBot()
            val successResponse = engageBot.successResponse
            
            var alternativeCustomerValues = AutoReplyPlaceHolder.buildValueMapFromCustomer(alternativeCustomer)
            if (alternativeCustomer.name == alternativeCustomer.phone) {
                alternativeCustomerValues = alternativeCustomerValues.toMutableMap().apply {
                    put("first_name", "")
                }
            }
            
            val messageToSend = AutoReplyPlaceHolder.renderTemplate(successResponse, alternativeCustomerValues)

            sendSmsUseCase(originalCustomer.phone, messageToSend)

            val updatedTransaction = transactionRepository.swapCustomer(originalTransaction, alternativeCustomer)

            retryTransactionUseCase(updatedTransaction)
        } catch (e: Exception) {
            Log.e(TAG, "Error processing alternative number: ${e.message}", e)
        }
    }
}