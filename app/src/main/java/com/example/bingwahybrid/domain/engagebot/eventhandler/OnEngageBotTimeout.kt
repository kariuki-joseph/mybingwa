package com.example.bingwahybrid.domain.engagebot.eventhandler

import java.util.UUID

interface OnEngageBotTimeout {
    suspend fun onSessionTimeout(transactionId: UUID)
}