package com.onebingwa.app.infrastructure.sms.handlers

import android.util.Log
import com.onebingwa.app.domain.customers.repository.CustomerRepository
import com.onebingwa.app.domain.customers.usecases.GetOrCreateCustomerUseCase
import com.onebingwa.app.domain.enums.AppSetting
import com.onebingwa.app.domain.settings.repository.SettingsRepository
import com.onebingwa.app.domain.transactions.repository.TransactionRepository
import com.onebingwa.app.domain.sms.handler.PrioritizedSmsHandler
import com.onebingwa.app.domain.sms.messageextractor.MessageExtractor
import com.onebingwa.app.domain.sms.model.SmsContext
import com.onebingwa.app.domain.sms.model.SmsSender
import com.onebingwa.app.domain.transactions.usecases.RetryTransactionUseCase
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