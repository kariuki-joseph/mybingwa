package com.example.bingwahybrid.infrastructure.sms.handlers

import android.util.Log
import com.example.bingwahybrid.domain.customers.repository.CustomerRepository
import com.example.bingwahybrid.domain.customers.usecases.GetOrCreateCustomerUseCase
import com.example.bingwahybrid.domain.enums.AppSetting
import com.example.bingwahybrid.domain.settings.repository.SettingsRepository
import com.example.bingwahybrid.domain.transactions.repository.TransactionRepository
import com.example.bingwahybrid.domain.sms.handler.PrioritizedSmsHandler
import com.example.bingwahybrid.domain.sms.messageextractor.MessageExtractor
import com.example.bingwahybrid.domain.sms.model.SmsContext
import com.example.bingwahybrid.domain.sms.model.SmsSender
import com.example.bingwahybrid.domain.transactions.usecases.RetryTransactionUseCase
import javax.inject.Inject
import javax.inject.Named

class UnmaskedTransactionHandler @Inject constructor(
    private val settingsRepository: SettingsRepository,
    @Named("unmaskedTransactionMessageExtractor")
    private val messageExtractor: MessageExtractor,
    private val transactionRepository: TransactionRepository,
    private val customerRepository: CustomerRepository,
    private val getOrCreateCustomerUseCase: GetOrCreateCustomerUseCase,
    private val retryTransactionUseCase: RetryTransactionUseCase
) : PrioritizedSmsHandler {
    override val priority: Int = 30

    override suspend fun canHandle(context: SmsContext): Boolean {
        val regex = Regex(
            "Your request for M-PESA Transaction ID ([A-Z0-9]+) has been approved\\.?",
            RegexOption.IGNORE_CASE
        )

        if (!regex.containsMatchIn(context.message)) return false

        val isProcessMpesaMessagesEnabled =
            settingsRepository.getSetting(AppSetting.PROCESS_MPESA_MESSAGES).toBoolean()

        if (!isProcessMpesaMessagesEnabled) return false

        if (context.sender != SmsSender.SAFARICOM_334) return false

        return true
    }

    override suspend fun handle(context: SmsContext) {
        val isProcessMpesaMessagesEnabled =
            settingsRepository.getSetting(AppSetting.PROCESS_MPESA_MESSAGES).toBoolean()
        if (!isProcessMpesaMessagesEnabled) return

        val details = messageExtractor.extractDetails(context.message)

        val originalTransaction =
            transactionRepository.getTransactionByMpesaCode(details.mpesaCode) ?: return

        val defaultMaskCustomer = customerRepository.getDefaultMaskedCustomer()
        if (originalTransaction.customer.id != defaultMaskCustomer.id) return

        val updatedCustomer = getOrCreateCustomerUseCase(details.senderPhone, details.senderName)

        transactionRepository.swapCustomer(originalTransaction, updatedCustomer)

        val updatedTransaction =
            originalTransaction.copy(customer = updatedCustomer.copy(name = details.senderName))

        retryTransactionUseCase(updatedTransaction)
    }
}