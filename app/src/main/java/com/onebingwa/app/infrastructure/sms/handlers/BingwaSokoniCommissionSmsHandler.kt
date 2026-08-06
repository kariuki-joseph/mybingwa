package com.onebingwa.app.infrastructure.sms.handlers

import android.util.Log
import com.onebingwa.app.domain.customers.repository.CustomerRepository
import com.onebingwa.app.domain.model.Transaction
import com.onebingwa.app.domain.transactions.repository.TransactionRepository
import com.onebingwa.app.domain.sms.handler.PrioritizedSmsHandler
import com.onebingwa.app.domain.sms.model.BingwaSokoniCommissionMessage
import com.onebingwa.app.domain.sms.model.SmsContext
import com.onebingwa.app.domain.transactions.usecases.MarkTransactionAsSuccessfulUseCase
import com.onebingwa.app.domain.utils.formatPhoneToTenDigits
import javax.inject.Inject

private const val TAG = "BingwaSokoniCommissionSmsHandler"
private const val LOOKBACK_MS = 3 * 60 * 60 * 1000L

class BingwaSokoniCommissionSmsHandler @Inject constructor(
    private val transactionRepository: TransactionRepository,
    private val customerRepository: CustomerRepository,
    private val markTransactionAsSuccessfulUseCase: MarkTransactionAsSuccessfulUseCase,
) : PrioritizedSmsHandler {
    override val priority: Int = 50

    override suspend fun canHandle(context: SmsContext): Boolean = false

    override suspend fun handle(context: SmsContext) {
        try {
            val transaction = findLegacyPendingTransaction(context.message) ?: return
            markTransactionAsSuccessfulUseCase(transaction, context.message)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to process commission message", e)
        }
    }

    private suspend fun findLegacyPendingTransaction(message: String): Transaction? {
        val commissionMessage = BingwaSokoniCommissionMessage(message = message)
        val customerPhone = commissionMessage.customerNumber
        if (customerPhone.isEmpty()) return null

        val customer = customerRepository.getCustomerByPhoneOrNull(
            formatPhoneToTenDigits(customerPhone),
        ) ?: return null

        val sinceMillis = System.currentTimeMillis() - LOOKBACK_MS
        return transactionRepository.getStrictModeCandidateTransactions(customer, sinceMillis)
            .firstOrNull { it.offer?.completionMessage.isNullOrBlank() }
    }
}
