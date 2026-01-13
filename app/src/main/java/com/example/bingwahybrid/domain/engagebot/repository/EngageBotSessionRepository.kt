package com.example.bingwahybrid.domain.engagebot.repository

import com.example.bingwahybrid.domain.engagebot.enums.SessionTerminationReason
import com.example.bingwahybrid.domain.engagebot.model.EngageBotSession
import java.util.UUID

interface EngageBotSessionRepository {
    suspend fun startSession(customerId: UUID, transactionId: UUID)
    suspend fun endSession(customerId: UUID, reason: SessionTerminationReason? = null)
    suspend fun hasActiveSession(customerId: UUID): Boolean
    suspend fun getActiveSession(customerId: UUID): EngageBotSession?
    suspend fun registerInvalidInput(customerId: UUID)
    suspend fun onValidAlternativeNumber(customerId: UUID, alternativeNumber: String)
}