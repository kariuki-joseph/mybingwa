package com.example.bingwahybrid.domain.engagebot.lifecycle

import com.example.bingwahybrid.domain.customers.model.Customer
import com.example.bingwahybrid.domain.engagebot.enums.SessionTerminationReason
import com.example.bingwahybrid.domain.engagebot.model.EngageBotSession
import com.example.bingwahybrid.domain.model.Transaction

abstract class EngageBotSessionLifecycle {

    suspend fun startSession(customer: Customer, transaction: Transaction) {
        if (hasActiveSession(customer)) {
            endSession(customer, SessionTerminationReason.MULTIPLE_SESSIONS)
        }

        val session = EngageBotSession(
            customer = customer,
            transaction = transaction,
            isActive = true,
        )

        persistStart(session)
        onSessionStarted(toContext(session))
    }

    suspend fun processInboundMessage(customer: Customer, message: String) {
        try {
            val alternativeNumber = extractAlternativeNumberFromMessage(message)
            if (alternativeNumber == null) {
                registerInvalidInput(customer)
            } else {
                onValidAlternativeNumber(customer, alternativeNumber)
            }
        } catch (e: Exception) {
            onInboundMessageFailed(e)
        }
    }

    suspend fun processSessionTimeout(transaction: Transaction) {
        val customer = transaction.customer
        if (hasActiveSession(customer)) {
            endSession(customer, SessionTerminationReason.TIMEOUT)
        } else {
            onOrphanedSessionTimeout(transaction)
        }
    }

    suspend fun endSession(customer: Customer, reason: SessionTerminationReason? = null) {
        val session = loadActiveSession(customer) ?: return
        val ctx = toContext(session)

        when (reason) {
            SessionTerminationReason.TIMEOUT -> onSessionEnding(ctx, reason)
            SessionTerminationReason.MULTIPLE_SESSIONS -> onSessionEnding(ctx, reason)
            else -> Unit
        }

        persistEnd(customer)
        persistDelete(customer)
        onSessionEnded(ctx)
    }

    abstract suspend fun hasActiveSession(customer: Customer): Boolean

    suspend fun registerInvalidInput(customer: Customer) {
        val session = loadActiveSession(customer) ?: return
        val ctx = toContext(session)

        persistIncrementInvalidAttempt(customer, System.currentTimeMillis())

        val currentAttempt = session.invalidAttemptCount + 1
        onInvalidInput(ctx, currentAttempt, MAX_INVALID_ATTEMPTS)

        if (currentAttempt >= MAX_INVALID_ATTEMPTS) {
            endSession(customer, SessionTerminationReason.TOO_MANY_INVALID_ATTEMPTS)
        }
    }

    suspend fun onValidAlternativeNumber(customer: Customer, alternativeNumber: String) {
        val session = loadActiveSession(customer) ?: return
        val ctx = toContext(session)

        onAlternativeNumberReceived(ctx, alternativeNumber)
        endSession(customer, SessionTerminationReason.SUCCESS)
    }

    protected open fun extractAlternativeNumberFromMessage(message: String): String? = null

    protected open suspend fun onInboundMessageFailed(error: Exception) {}

    protected open suspend fun onSessionStarted(ctx: EngageBotSessionContext) {}

    protected open suspend fun onInvalidInput(
        ctx: EngageBotSessionContext,
        currentAttempt: Int,
        maxAttempts: Int,
    ) {
    }

    protected open suspend fun onAlternativeNumberReceived(
        ctx: EngageBotSessionContext,
        alternativeNumber: String,
    ) {
    }

    protected open suspend fun onSessionEnding(
        ctx: EngageBotSessionContext,
        reason: SessionTerminationReason,
    ) {
    }

    protected open suspend fun onSessionEnded(ctx: EngageBotSessionContext) {}

    protected open suspend fun onOrphanedSessionTimeout(transaction: Transaction) {}

    protected abstract suspend fun persistStart(session: EngageBotSession)

    protected abstract suspend fun persistEnd(customer: Customer)

    protected abstract suspend fun persistDelete(customer: Customer)

    protected abstract suspend fun persistIncrementInvalidAttempt(customer: Customer, time: Long)

    protected abstract suspend fun loadActiveSession(customer: Customer): EngageBotSession?

    private fun toContext(session: EngageBotSession) = EngageBotSessionContext(session)

    companion object {
        const val MAX_INVALID_ATTEMPTS = 3
    }
}