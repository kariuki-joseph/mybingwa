package com.onebingwa.app.domain.engagebot.lifecycle

import com.onebingwa.app.domain.customers.model.Customer
import com.onebingwa.app.domain.engagebot.model.EngageBotSession
import com.onebingwa.app.domain.model.Transaction

data class EngageBotSessionContext(
    val session: EngageBotSession,
) {
    val customer: Customer get() = session.customer
    val transaction: Transaction get() = session.transaction
}
