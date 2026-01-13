package com.example.bingwahybrid.domain.engagebot.eventhandler

import java.util.UUID

interface OnAlternativeEngageNumber {
    suspend fun onAlternativeNumberReceived(transactionId: UUID, alternativeNumber: String)
}