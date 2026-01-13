package com.example.bingwahybrid.infrastructure.engagebot.handlers

import android.util.Log
import com.example.bingwahybrid.domain.engagebot.eventhandler.OnEngageBotTimeout
import com.example.bingwahybrid.domain.engagebot.repository.EngageBotRepository
import com.example.bingwahybrid.domain.repository.CustomerRepository
import com.example.bingwahybrid.domain.usecase.SendSmsUseCase
import java.util.UUID
import javax.inject.Inject

private const val TAG = "EngageBotTimeOutHandler"

class EngageBotTimeoutHandler @Inject constructor(
    private val customerRepository: CustomerRepository,
    private val engageBotRepository: EngageBotRepository,
    private val sendSmsUseCase: SendSmsUseCase
) : OnEngageBotTimeout {
    override suspend fun onSessionTimeout(
        customerId: UUID,
        transactionId: UUID
    ) {
        try {
            val customer = customerRepository.getCustomerByStableId(customerId) ?: return
            val engageBot = engageBotRepository.getEngageBot()
            val timeoutMessage = engageBot.sessionTimeoutResponse

            sendSmsUseCase(
                receiverPhone = customer.phone,
                message = timeoutMessage
            )
        } catch (e: Exception) {
            Log.e(TAG, "EngageBotTimeout: ${e.localizedMessage}", e)
        }
    }
}