package com.onebingwa.app.engagebot.domain.lifecycle

import com.onebingwa.app.transactions.domain.model.TransactionParty
import com.onebingwa.app.engagebot.domain.enums.SessionTerminationReason
import com.onebingwa.app.engagebot.domain.model.EngageBotSession
import com.onebingwa.app.engagebot.domain.model.isTopUpSession
import com.onebingwa.app.engagebot.domain.port.inbound.EngageBotSessionPort
import com.onebingwa.app.transactions.domain.model.Transaction
import com.onebingwa.app.sms.domain.model.SmsMessage
import com.onebingwa.app.offers.domain.port.outbound.OfferStorePort

abstract class EngageBotSessionLifecycle(
    protected val offerRepository: OfferStorePort,
) : EngageBotSessionPort {

    suspend fun startSession(
        customer: TransactionParty,
        transaction: Transaction,
        engagedAmount: Int = transaction.amount,
        engageMessage: String? = null,
        isTopUp: Boolean = false,
    ) {
        if (hasActiveSession(customer)) {
            endSession(customer, SessionTerminationReason.MULTIPLE_SESSIONS)
        }

        val session = EngageBotSession(
            customer = customer,
            transaction = transaction,
            isActive = true,
            engagedAmount = engagedAmount,
            engageMessage = engageMessage,
            isTopUp = isTopUp,
        )

        persistStart(session)
        onSessionStarted(toContext(session))
    }

    override suspend fun getActiveSession(customer: TransactionParty): EngageBotSession? =
        loadActiveSession(customer)

    override suspend fun processTopUpPayment(
        customer: TransactionParty,
        paidAmount: Int,
        sms: SmsMessage,
    ): Boolean {
        val session = loadActiveSession(customer) ?: return false
        if (!session.isTopUpSession(paidAmount, offerRepository)) return false

        val ctx = toContext(session)
        onTopUpReceived(ctx, paidAmount, sms)
        endSession(customer, SessionTerminationReason.SUCCESS)
        return true
    }

    override suspend fun processInboundMessage(customer: TransactionParty, message: String) {
        val session = loadActiveSession(customer) ?: return
        if (session.isTopUpSession()) return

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

    suspend fun endSession(customer: TransactionParty, reason: SessionTerminationReason? = null) {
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

    abstract suspend fun hasActiveSession(customer: TransactionParty): Boolean

    suspend fun registerInvalidInput(customer: TransactionParty) {
        val session = loadActiveSession(customer) ?: return
        val ctx = toContext(session)

        persistIncrementInvalidAttempt(customer, System.currentTimeMillis())

        val currentAttempt = session.invalidAttemptCount + 1
        onInvalidInput(ctx, currentAttempt, MAX_INVALID_ATTEMPTS)

        if (currentAttempt >= MAX_INVALID_ATTEMPTS) {
            endSession(customer, SessionTerminationReason.TOO_MANY_INVALID_ATTEMPTS)
        }
    }

    suspend fun onValidAlternativeNumber(customer: TransactionParty, alternativeNumber: String) {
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

    protected open suspend fun onTopUpReceived(
        ctx: EngageBotSessionContext,
        paidAmount: Int,
        sms: SmsMessage,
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

    protected abstract suspend fun persistEnd(customer: TransactionParty)

    protected abstract suspend fun persistDelete(customer: TransactionParty)

    protected abstract suspend fun persistIncrementInvalidAttempt(customer: TransactionParty, time: Long)

    protected abstract suspend fun loadActiveSession(customer: TransactionParty): EngageBotSession?

    private fun toContext(session: EngageBotSession) = EngageBotSessionContext(session)

    companion object {
        const val MAX_INVALID_ATTEMPTS = 3
    }
}