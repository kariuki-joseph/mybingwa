package com.example.bingwahybrid.domain.engagebot.eventhandler

import java.util.UUID

interface OnEngageBotTimeout {
    suspend fun onSessionTimeout(customerId: UUID, transactionId: UUID)
}