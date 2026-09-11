package com.onebingwa.app.engagebot.domain.model

import com.onebingwa.app.transactions.domain.model.TransactionParty
import com.onebingwa.app.transactions.domain.model.Transaction

data class EngageBotSession(
    val customer: TransactionParty,
    val transaction: Transaction,
    val isActive: Boolean = false,
    val invalidAttemptCount: Int = 0,
    val lastInteractionTime: Long = System.currentTimeMillis(),
    val engagedAmount: Int = 0,
    val engageMessage: String? = null,
    val isTopUp: Boolean = false,
)
