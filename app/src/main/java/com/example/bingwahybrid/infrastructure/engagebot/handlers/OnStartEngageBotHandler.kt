package com.example.bingwahybrid.infrastructure.engagebot.handlers

import android.content.Context
import android.util.Log
import com.example.bingwahybrid.domain.engagebot.eventhandler.OnStartEngageBot
import com.example.bingwahybrid.domain.engagebot.model.EngageBotDefaults
import com.example.bingwahybrid.domain.model.AutoReplyPlaceHolder
import com.example.bingwahybrid.domain.repository.CustomerRepository
import com.example.bingwahybrid.domain.usecase.SendSmsUseCase
import com.example.bingwahybrid.infrastructure.engagebot.workers.managers.EngageBotTimeoutWorkManager
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.UUID
import javax.inject.Inject

private const val TAG = "OnStartEngageBotHandler"

class OnStartEngageBotHandler @Inject constructor(
    @ApplicationContext private val context: Context,
    private val customerRepository: CustomerRepository,
    private val sendSmsUseCase: SendSmsUseCase
) : OnStartEngageBot {
    override suspend fun onStartEngageBot(
        customerId: UUID,
        transactionId: UUID
    ) {
        try {
            val customer = customerRepository.getCustomerByStableId(customerId) ?: return
            val values = AutoReplyPlaceHolder.buildValueMapFromCustomer(customer)
            val message = AutoReplyPlaceHolder.renderTemplate(EngageBotDefaults.ENGAGE_MESSAGE, values)

            sendSmsUseCase(
                receiverPhone = customer.phone,
                message = message
            )

            // Schedule timeout worker
            EngageBotTimeoutWorkManager.scheduleTimeoutWorker(context, transactionId)
        } catch (e: Exception) {
            Log.e(TAG, "Error in onStartEngageBot: ${e.message}", e)
        }
    }
}