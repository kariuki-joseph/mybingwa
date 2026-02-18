package com.example.bingwahybrid.domain.engagebot.eventhandler

import java.util.UUID

interface OnMultipleSessions {
    suspend fun onMultipleSessions(transactionId: UUID)
}
