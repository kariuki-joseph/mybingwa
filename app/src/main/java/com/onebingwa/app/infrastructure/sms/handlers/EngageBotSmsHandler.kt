package com.onebingwa.app.infrastructure.sms.handlers

import com.onebingwa.app.domain.customers.repository.CustomerRepository
import com.onebingwa.app.domain.engagebot.lifecycle.EngageBotSessionLifecycle
import com.onebingwa.app.domain.engagebot.model.isTopUpSession
import com.onebingwa.app.domain.sms.handler.PrioritizedSmsHandler
import com.onebingwa.app.domain.sms.model.SmsContext
import com.onebingwa.app.domain.utils.formatPhoneToTenDigits
import javax.inject.Inject

class EngageBotSmsHandler @Inject constructor(
    private val customerRepository: CustomerRepository,
    private val engageBotSessionLifecycle: EngageBotSessionLifecycle,
) : PrioritizedSmsHandler {

    override val priority: Int = 100

    override suspend fun canHandle(context: SmsContext): Boolean {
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
