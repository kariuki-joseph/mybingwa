package com.example.bingwahybrid.domain.engagebot.eventhandler

import java.util.UUID

interface OnMultipleSessions {
    suspend fun onMultipleSessions(
        customerId: UUID,
        transactionId: UUID
    )
}
