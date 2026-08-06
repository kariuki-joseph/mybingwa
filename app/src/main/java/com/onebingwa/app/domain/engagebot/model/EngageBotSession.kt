package com.onebingwa.app.domain.engagebot.model

import com.onebingwa.app.domain.customers.model.Customer
import com.onebingwa.app.domain.model.Transaction

data class EngageBotSession(
    val customer: Customer,
    val transaction: Transaction,
    val isActive: Boolean = false,
    val invalidAttemptCount: Int = 0,
    val lastInteractionTime: Long = System.currentTimeMillis(),
    val engagedAmount: Int = 0,
    val engageMessage: String? = null,
    val isTopUp: Boolean = false,
)
