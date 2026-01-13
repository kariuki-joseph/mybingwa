package com.example.bingwahybrid.domain.engagebot.eventhandler

import java.util.UUID

interface OnInvalidInput {
    suspend fun onInvalidInput(
        customerId: UUID,
        transactionId: UUID,
        currentAttempt: Int,
        maxAttempts: Int = 3
    )
}