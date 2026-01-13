package com.example.bingwahybrid.data.engagebot.repository

import com.example.bingwahybrid.data.engagebot.dao.EngageBotSessionDao
import com.example.bingwahybrid.data.engagebot.mappers.toDomain
import com.example.bingwahybrid.data.engagebot.mappers.toEntity
import com.example.bingwahybrid.domain.engagebot.enums.SessionTerminationReason
import com.example.bingwahybrid.domain.engagebot.eventhandler.OnAlternativeEngageNumber
import com.example.bingwahybrid.domain.engagebot.eventhandler.OnEngageBotSessionEnd
import com.example.bingwahybrid.domain.engagebot.eventhandler.OnEngageBotTimeout
import com.example.bingwahybrid.domain.engagebot.eventhandler.OnInvalidInput
import com.example.bingwahybrid.domain.engagebot.eventhandler.OnStartEngageBot
import com.example.bingwahybrid.domain.engagebot.model.EngageBotSession
import com.example.bingwahybrid.domain.engagebot.repository.EngageBotSessionRepository
import java.util.UUID
import javax.inject.Inject

class EngageBotSessionRepositoryImpl @Inject constructor(
    private val engageBotSessionDao: EngageBotSessionDao,
    private val onStartEngageBotHandler: OnStartEngageBot,
    private val invalidInputHandler: OnInvalidInput,
    private val onAlternativeEngageNumber: OnAlternativeEngageNumber,
    private val onEngageBotTimeout: OnEngageBotTimeout,
    private val onEngageBotSessionEnd: OnEngageBotSessionEnd
) : EngageBotSessionRepository {
    override suspend fun startSession(customerId: UUID, transactionId: UUID) {
        try {
            val session = EngageBotSession(
                customerId = customerId,
                transactionId = transactionId,
                isActive = true
            )

            engageBotSessionDao.startSession(session.toEntity())

            onStartEngageBotHandler.onStartEngageBot(customerId, transactionId)
        } catch (e: Exception) {
            throw e
        }
    }

    override suspend fun endSession(customerId: UUID, reason: SessionTerminationReason?) {
        try {
            // Get transactionId before ending session
            val session = engageBotSessionDao.getActiveSession(customerId.toString())
            val transactionId = session?.transactionId?.let { UUID.fromString(it) }

            engageBotSessionDao.endSession(customerId.toString())

            if (reason == SessionTerminationReason.TIMEOUT) {
                transactionId?.let {
                    onEngageBotTimeout.onSessionTimeout(
                        customerId = customerId,
                        transactionId = it
                    )
                }
            }

            engageBotSessionDao.deleteSessionForCustomer(customerId.toString())

            transactionId?.let {
                onEngageBotSessionEnd.onSessionEnd(it)
            }
        } catch (e: Exception) {
            throw e
        }
    }

    override suspend fun hasActiveSession(customerId: UUID): Boolean {
        try {
            return engageBotSessionDao.hasActiveSession(customerId.toString())
        } catch (e: Exception) {
            throw e
        }
    }

    override suspend fun getActiveSession(customerId: UUID): EngageBotSession? {
        try {
            return engageBotSessionDao.getActiveSession(customerId.toString())?.toDomain()
        } catch (e: Exception) {
            throw e
        }
    }

    override suspend fun registerInvalidInput(customerId: UUID) {
        try {
            val session = engageBotSessionDao.getActiveSession(customerId.toString()) ?: return
            val transactionId = UUID.fromString(session.transactionId)

            engageBotSessionDao.incrementInvalidAttempt(
                customerId = customerId.toString(),
                time = System.currentTimeMillis(),
            )

            val currentAttemptCount = session.invalidAttemptCount + 1
            val shouldEndSession = currentAttemptCount >= 3

            if (shouldEndSession) {
                engageBotSessionDao.endSession(customerId.toString())
            }

            invalidInputHandler.onInvalidInput(
                customerId = customerId,
                transactionId = transactionId,
                currentAttempt = currentAttemptCount
            )

            // Cancel timeout worker if session ended due to max attempts
            if (shouldEndSession) {
                onEngageBotSessionEnd.onSessionEnd(transactionId)
            }
        } catch (e: Exception) {
            throw e
        }
    }

    override suspend fun onValidAlternativeNumber(
        customerId: UUID,
        alternativeNumber: String
    ) {
        try {
            val session = engageBotSessionDao.getActiveSession(customerId.toString()) ?: return
            val transactionId = UUID.fromString(session.transactionId)

            onAlternativeEngageNumber.onAlternativeNumberReceived(
                transactionId = transactionId,
                alternativeNumber = alternativeNumber
            )

            engageBotSessionDao.endSession(customerId.toString())

            // Cancel timeout worker on successful engagement
            onEngageBotSessionEnd.onSessionEnd(transactionId)
        } catch (e: Exception) {
            throw e
        }
    }
}