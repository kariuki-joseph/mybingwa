package com.onebingwa.app.sms.infrastructure.handlers

import android.util.Log
import com.onebingwa.app.transactions.domain.model.Transaction
import com.onebingwa.app.transactions.domain.port.inbound.TransactionsPort
import com.onebingwa.app.sms.domain.handler.PrioritizedSmsHandler
import com.onebingwa.app.sms.domain.model.BingwaSokoniCommissionMessage
import com.onebingwa.app.sms.domain.model.SmsContext
import com.onebingwa.app.transactions.domain.usecases.MarkTransactionAsSuccessfulUseCase
import com.onebingwa.app.domain.utils.formatPhoneToTenDigits
import javax.inject.Inject

private const val TAG = "BingwaSokoniCommissionSmsHandler"
private const val LOOKBACK_MS = 3 * 60 * 60 * 1000L

class BingwaSokoniCommissionSmsHandler @Inject constructor(
    private val transactionRepository: TransactionsPort,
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

        val sinceMillis = System.currentTimeMillis() - LOOKBACK_MS
        return transactionRepository.getStrictModeCandidateTransactions(
            formatPhoneToTenDigits(customerPhone),
            sinceMillis,
        ).firstOrNull { it.offer?.completionMessage.isNullOrBlank() }
    }
}
