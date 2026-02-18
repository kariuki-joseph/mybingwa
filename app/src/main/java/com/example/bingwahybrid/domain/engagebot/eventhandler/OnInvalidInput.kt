package com.example.bingwahybrid.domain.engagebot.eventhandler

import java.util.UUID

interface OnInvalidInput {
    suspend fun onInvalidInput(
        transactionId: UUID,
        currentAttempt: Int,
        maxAttempts: Int = 3
    )
}