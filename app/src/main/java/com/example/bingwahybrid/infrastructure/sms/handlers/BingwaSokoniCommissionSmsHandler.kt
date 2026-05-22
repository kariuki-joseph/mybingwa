package com.example.bingwahybrid.infrastructure.sms.handlers

import android.content.Context
import android.util.Log
import androidx.work.WorkManager
import com.example.bingwahybrid.domain.customers.usecases.GetOrCreateCustomerUseCase
import com.example.bingwahybrid.domain.engagebot.lifecycle.EngageBotSessionLifecycle
import com.example.bingwahybrid.domain.engine.pipeline.chains.PostProcessingChain
import com.example.bingwahybrid.domain.engine.pipeline.chains.SuccessChain
import com.example.bingwahybrid.domain.enums.TransactionStatus
import com.example.bingwahybrid.domain.model.Transaction
import com.example.bingwahybrid.domain.repository.TransactionRepository
import com.example.bingwahybrid.domain.sms.enums.SmsType
import com.example.bingwahybrid.domain.sms.handler.PrioritizedSmsHandler
import com.example.bingwahybrid.domain.sms.model.BingwaSokoniCommissionMessage
import com.example.bingwahybrid.domain.sms.model.SmsContext
import com.example.bingwahybrid.domain.sms.utils.getSmsType
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

private const val TAG = "BingwaSokoniCommissionSmsHandler"

class BingwaSokoniCommissionSmsHandler @Inject constructor(
    @ApplicationContext private val context: Context,
    private val transactionRepository: TransactionRepository,
    private val getOrCreateCustomerUseCase: GetOrCreateCustomerUseCase,
    private val engageBotSessionLifecycle: EngageBotSessionLifecycle,
    private val successChain: SuccessChain,
    private val postProcessingChain: PostProcessingChain
) : PrioritizedSmsHandler {
    override val priority: Int = 50

    override suspend fun canHandle(context: SmsContext): Boolean {
        return getSmsType(context.message) === SmsType.BINGWA_SOKONI_COMMISSION
    }

    override suspend fun handle(context: SmsContext) {
        try {
            val commissionMessage = BingwaSokoniCommissionMessage(message = context.message)
            val customerPhone = commissionMessage.customerNumber

            if (customerPhone.isEmpty()) return

            val customer = getOrCreateCustomerUseCase(customerPhone, customerPhone)

            val lastTransaction =
                transactionRepository.getFirstBingwaTransactionTodayForCustomer(customer)
                    ?: return

            if (lastTransaction.status != TransactionStatus.SUCCESS) {
                try {
                    successChain.proceed(
                        lastTransaction.copy(
                            status = TransactionStatus.SUCCESS,
                            responseMessage = context.message,
                        )
                    )
                } finally {
                    cleanupTransactionWorkers(lastTransaction)
                    postProcessingChain.proceed(lastTransaction)
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to process commission message", e)
        }
    }

    private suspend fun cleanupTransactionWorkers(transaction: Transaction) {
        when (transaction.status) {
            TransactionStatus.RESCHEDULED -> {
                WorkManager.getInstance(context).cancelAllWorkByTag(transaction.id.toString())
            }

            TransactionStatus.ENGAGE_BOT_ACTIVE -> {
                engageBotSessionLifecycle.endSession(transaction.customer)
            }

            else -> {}
        }
    }
}