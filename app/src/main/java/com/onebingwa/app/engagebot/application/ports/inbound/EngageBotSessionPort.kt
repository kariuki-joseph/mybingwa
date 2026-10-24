package com.onebingwa.app.engagebot.application.ports.inbound

import com.onebingwa.app.transactions.domain.model.TransactionParty
import com.onebingwa.app.engagebot.domain.model.EngageBotSession
import com.onebingwa.app.sms.domain.model.SmsMessage

/** Cross-feature port used by SMS handlers to drive engage-bot sessions. */
interface EngageBotSessionPort {
    suspend fun getActiveSession(customer: TransactionParty): EngageBotSession?

    suspend fun processInboundMessage(customer: TransactionParty, message: String)

    suspend fun processTopUpPayment(
        customer: TransactionParty,
        paidAmount: Int,
        sms: SmsMessage,
    ): Boolean
}
