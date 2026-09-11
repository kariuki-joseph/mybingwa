package com.onebingwa.app.sms.infrastructure.handlers

import com.onebingwa.app.transactions.domain.model.TransactionParty
import com.onebingwa.app.transactions.domain.port.inbound.TransactionsPort
import com.onebingwa.app.sms.domain.handler.PrioritizedSmsHandler
import com.onebingwa.app.sms.domain.messageextractor.MessageExtractor
import com.onebingwa.app.sms.domain.model.SmsContext
import com.onebingwa.app.sms.domain.model.SmsSender
import com.onebingwa.app.transactions.domain.usecases.RetryTransactionUseCase
import javax.inject.Inject
import javax.inject.Named

class UnmaskedTransactionHandler @Inject constructor(
    @Named("unmaskedTransactionMessageExtractor")
    private val messageExtractor: MessageExtractor,
    private val transactionRepository: TransactionsPort,
    private val retryTransactionUseCase: RetryTransactionUseCase,
) : PrioritizedSmsHandler {
    override val priority: Int = 30

    override suspend fun canHandle(context: SmsContext): Boolean {
        val regex = Regex(
            "Your request for M-PESA Transaction ID ([A-Z0-9]+) has been approved\\.?",
            RegexOption.IGNORE_CASE
        )

        if (!regex.containsMatchIn(context.message)) return false

        if (context.sender != SmsSender.SAFARICOM_334) return false

        return true
    }

    override suspend fun handle(context: SmsContext) {
        val details = messageExtractor.extractDetails(context.message)

        val originalTransaction =
            transactionRepository.getTransactionByMpesaCode(details.mpesaCode) ?: return

        if (originalTransaction.customer.phone != TransactionParty.MASKED_PHONE) return

        val updatedCustomer = TransactionParty.of(details.senderPhone, details.senderName)

        transactionRepository.swapCustomer(originalTransaction, updatedCustomer)

        val updatedTransaction =
            originalTransaction.copy(customer = updatedCustomer.copy(name = details.senderName))

        retryTransactionUseCase(updatedTransaction)
    }
}
