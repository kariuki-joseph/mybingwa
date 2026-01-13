package com.example.bingwahybrid.domain.engagebot.eventhandler

import java.util.UUID

interface OnEngageBotSessionEnd {
    suspend fun onSessionEnd(transactionId: UUID)
}

