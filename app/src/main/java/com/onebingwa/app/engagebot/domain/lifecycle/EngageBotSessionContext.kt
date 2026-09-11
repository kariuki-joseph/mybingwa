package com.onebingwa.app.engagebot.domain.lifecycle

import com.onebingwa.app.transactions.domain.model.TransactionParty
import com.onebingwa.app.engagebot.domain.model.EngageBotSession
import com.onebingwa.app.transactions.domain.model.Transaction

data class EngageBotSessionContext(
    val session: EngageBotSession,
) {
    val customer: TransactionParty get() = session.customer
    val transaction: Transaction get() = session.transaction
}
