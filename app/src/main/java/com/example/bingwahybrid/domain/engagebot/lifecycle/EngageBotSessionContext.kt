package com.example.bingwahybrid.domain.engagebot.lifecycle

import com.example.bingwahybrid.domain.customers.model.Customer
import com.example.bingwahybrid.domain.engagebot.model.EngageBotSession
import com.example.bingwahybrid.domain.model.Transaction

data class EngageBotSessionContext(
    val session: EngageBotSession,
) {
    val customer: Customer get() = session.customer
    val transaction: Transaction get() = session.transaction
}
