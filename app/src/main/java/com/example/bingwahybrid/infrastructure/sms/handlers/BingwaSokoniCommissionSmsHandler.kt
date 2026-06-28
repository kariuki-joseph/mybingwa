package com.example.bingwahybrid.infrastructure.sms.handlers

import android.util.Log
import com.example.bingwahybrid.domain.customers.usecases.GetOrCreateCustomerUseCase
import com.example.bingwahybrid.domain.model.Transaction
import com.example.bingwahybrid.domain.repository.TransactionRepository
import com.example.bingwahybrid.domain.sms.enums.SmsType
import com.example.bingwahybrid.domain.sms.handler.PrioritizedSmsHandler
import com.example.bingwahybrid.domain.sms.model.BingwaSokoniCommissionMessage
import com.example.bingwahybrid.domain.sms.model.SmsContext
import com.example.bingwahybrid.domain.usecase.MarkTransactionAsSuccessfulUseCase
import com.example.bingwahybrid.domain.sms.utils.getSmsType
import javax.inject.Inject

private const val TAG = "BingwaSokoniCommissionSmsHandler"

class BingwaSokoniCommissionSmsHandler @Inject constructor(
    private val transactionRepository: TransactionRepository,
    private val getOrCreateCustomerUseCase: GetOrCreateCustomerUseCase,
    private val markTransactionAsSuccessfulUseCase: MarkTransactionAsSuccessfulUseCase,
) : PrioritizedSmsHandler {
    override val priority: Int = 50

    override suspend fun canHandle(context: SmsContext): Boolean {
        if (context.isReplay) return false
        if (getSmsType(context.message) !== SmsType.BINGWA_SOKONI_COMMISSION) return false
        return findLegacyPendingTransaction(context.message) != null
    }

    override suspend fun handle(context: SmsContext) {
        if (context.isReplay) return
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

        val customer = getOrCreateCustomerUseCase(customerPhone, customerPhone)
        return transactionRepository.getPendingAwaitingCommissionForCustomer(customer)
            .firstOrNull { it.offer?.completionMessage.isNullOrBlank() }
    }
}
