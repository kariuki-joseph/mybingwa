package com.example.bingwahybrid.infrastructure.sms.handler

import com.example.bingwahybrid.domain.engagebot.EngageBotService
import com.example.bingwahybrid.domain.engagebot.repository.EngageBotSessionRepository
import com.example.bingwahybrid.domain.sms.handler.PrioritizedSmsHandler
import com.example.bingwahybrid.domain.sms.model.SmsContext
import com.example.bingwahybrid.domain.customers.usecases.GetOrCreateCustomerUseCase
import javax.inject.Inject

class EngageBotSmsHandler @Inject constructor(
    private val getOrCreateCustomerUseCase: GetOrCreateCustomerUseCase,
    private val engageBotSessionRepository: EngageBotSessionRepository,
    private val engageBotService: EngageBotService
) : PrioritizedSmsHandler {

    override val priority: Int = 100

    override suspend fun canHandle(context: SmsContext): Boolean {
        val customer = getOrCreateCustomerUseCase(context.sender, context.sender)
        val customerId = customer.stableId ?: return false

        return engageBotSessionRepository.hasActiveSession(customerId)
    }

    override suspend fun handle(context: SmsContext) {
        engageBotService.processReply(
            senderPhone = context.sender,
            message = context.message
        )
    }
}