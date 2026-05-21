package com.example.bingwahybrid.domain.engagebot.model

import com.example.bingwahybrid.domain.customers.model.Customer
import com.example.bingwahybrid.domain.model.Transaction

data class EngageBotSession(
    val customer: Customer,
    val transaction: Transaction,
    val isActive: Boolean = false,
    val invalidAttemptCount: Int = 0,
    val lastInteractionTime: Long = System.currentTimeMillis(),
)
