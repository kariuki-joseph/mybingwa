package com.example.bingwahybrid.domain.engagebot.eventhandler

import java.util.UUID

interface OnStartEngageBot {
    suspend fun onStartEngageBot(customerId: UUID, transactionId: UUID)
}