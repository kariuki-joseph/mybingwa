package com.example.bingwahybrid.infrastructure.sms.handlers

import com.example.bingwahybrid.domain.engagebot.lifecycle.EngageBotSessionLifecycle
import com.example.bingwahybrid.domain.sms.handler.PrioritizedSmsHandler
import com.example.bingwahybrid.domain.sms.model.SmsContext
import com.example.bingwahybrid.domain.customers.usecases.GetOrCreateCustomerUseCase
import javax.inject.Inject

class EngageBotSmsHandler @Inject constructor(
    private val getOrCreateCustomerUseCase: GetOrCreateCustomerUseCase,
    private val engageBotSessionLifecycle: EngageBotSessionLifecycle,
) : PrioritizedSmsHandler {

    override val priority: Int = 100

    override suspend fun canHandle(context: SmsContext): Boolean {
        val customer = getOrCreateCustomerUseCase(context.sender, context.sender)

        return engageBotSessionLifecycle.hasActiveSession(customer)
    }

    override suspend fun handle(context: SmsContext) {
        val customer = getOrCreateCustomerUseCase(context.sender, context.sender)
        engageBotSessionLifecycle.processInboundMessage(customer, context.message)
    }
}