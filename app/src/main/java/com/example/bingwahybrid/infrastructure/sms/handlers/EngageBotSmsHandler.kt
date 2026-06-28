package com.example.bingwahybrid.infrastructure.sms.handlers

import com.example.bingwahybrid.domain.engagebot.lifecycle.EngageBotSessionLifecycle
import com.example.bingwahybrid.domain.engagebot.model.isTopUpSession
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
        if (context.isReplay) return false
        val customer = getOrCreateCustomerUseCase(context.sender, context.sender)
        val session = engageBotSessionLifecycle.getActiveSession(customer) ?: return false
        return !session.isTopUpSession()
    }

    override suspend fun handle(context: SmsContext) {
        val customer = getOrCreateCustomerUseCase(context.sender, context.sender)
        engageBotSessionLifecycle.processInboundMessage(customer, context.message)
    }
}