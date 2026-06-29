package com.example.bingwahybrid.infrastructure.sms.handlers

import com.example.bingwahybrid.domain.customers.repository.CustomerRepository
import com.example.bingwahybrid.domain.engagebot.lifecycle.EngageBotSessionLifecycle
import com.example.bingwahybrid.domain.engagebot.model.isTopUpSession
import com.example.bingwahybrid.domain.sms.handler.PrioritizedSmsHandler
import com.example.bingwahybrid.domain.sms.model.SmsContext
import com.example.bingwahybrid.domain.utils.formatPhoneToTenDigits
import javax.inject.Inject

class EngageBotSmsHandler @Inject constructor(
    private val customerRepository: CustomerRepository,
    private val engageBotSessionLifecycle: EngageBotSessionLifecycle,
) : PrioritizedSmsHandler {

    override val priority: Int = 100

    override suspend fun canHandle(context: SmsContext): Boolean {
        if (context.isReplay) return false
        val formattedPhone = formatPhoneToTenDigits(context.sender)
        val customer = customerRepository.getCustomerByPhoneOrNull(formattedPhone) ?: return false
        val session = engageBotSessionLifecycle.getActiveSession(customer) ?: return false
        return !session.isTopUpSession()
    }

    override suspend fun handle(context: SmsContext) {
        val formattedPhone = formatPhoneToTenDigits(context.sender)
        val customer = customerRepository.getCustomerByPhoneOrNull(formattedPhone) ?: return
        engageBotSessionLifecycle.processInboundMessage(customer, context.message)
    }
}
