package com.onebingwa.app.sms.infrastructure.handlers

import com.onebingwa.app.engagebot.domain.port.inbound.EngageBotSessionPort
import com.onebingwa.app.engagebot.domain.model.isTopUpSession
import com.onebingwa.app.sms.domain.handler.PrioritizedSmsHandler
import com.onebingwa.app.sms.domain.model.SmsContext
import com.onebingwa.app.transactions.domain.model.TransactionParty
import com.onebingwa.app.domain.utils.formatPhoneToTenDigits
import javax.inject.Inject

class EngageBotSmsHandler @Inject constructor(
    private val engageBotSessionLifecycle: EngageBotSessionPort,
) : PrioritizedSmsHandler {

    override val priority: Int = 100

    override suspend fun canHandle(context: SmsContext): Boolean {
        val party = TransactionParty(phone = formatPhoneToTenDigits(context.sender))
        val session = engageBotSessionLifecycle.getActiveSession(party) ?: return false
        return !session.isTopUpSession()
    }

    override suspend fun handle(context: SmsContext) {
        val party = TransactionParty(phone = formatPhoneToTenDigits(context.sender))
        engageBotSessionLifecycle.processInboundMessage(party, context.message)
    }
}
