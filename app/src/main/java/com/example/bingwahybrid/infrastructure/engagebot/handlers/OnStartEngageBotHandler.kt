package com.example.bingwahybrid.infrastructure.engagebot.handlers

import android.content.Context
import android.util.Log
import com.example.bingwahybrid.domain.engagebot.eventhandler.OnStartEngageBot
import com.example.bingwahybrid.domain.engagebot.model.EngageBotDefaults
import com.example.bingwahybrid.domain.model.AutoReplyPlaceHolder
import com.example.bingwahybrid.domain.repository.TransactionRepository
import com.example.bingwahybrid.domain.messaging.usecase.SendSmsUseCase
import com.example.bingwahybrid.infrastructure.engagebot.workers.managers.EngageBotTimeoutWorkManager
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.UUID
import javax.inject.Inject

private const val TAG = "OnStartEngageBotHandler"

class OnStartEngageBotHandler @Inject constructor(
    @ApplicationContext private val context: Context,
    private val transactionRepository: TransactionRepository,
    private val sendSmsUseCase: SendSmsUseCase
) : OnStartEngageBot {
    override suspend fun onStartEngageBot(transactionId: UUID) {
        try {
            val transaction = transactionRepository.getTransactionById(transactionId) ?: return
            val customer = transaction.customer
            val values = AutoReplyPlaceHolder.buildValueMapFromCustomer(customer)
            val message = AutoReplyPlaceHolder.renderTemplate(EngageBotDefaults.ENGAGE_MESSAGE, values)

            sendSmsUseCase(
                receiverPhone = customer.phone,
                message = message
            )
            
            EngageBotTimeoutWorkManager.scheduleTimeoutWorker(context, transactionId)
        } catch (e: Exception) {
            Log.e(TAG, "Error in onStartEngageBot: ${e.message}", e)
        }
    }
}