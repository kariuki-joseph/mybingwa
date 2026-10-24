package com.onebingwa.app.engagebot.infrastructure.lifecycle

import com.onebingwa.app.engagebot.infrastructure.dao.EngageBotSessionDao
import com.onebingwa.app.engagebot.infrastructure.mappers.toEntity
import com.onebingwa.app.transactions.domain.model.TransactionParty
import com.onebingwa.app.engagebot.domain.lifecycle.EngageBotSessionLifecycle
import com.onebingwa.app.engagebot.domain.model.EngageBotSession
import com.onebingwa.app.offers.application.ports.outbound.OfferStorePort
import javax.inject.Inject

open class RoomEngageBotSessionLifecycle @Inject constructor(
    protected val engageBotSessionDao: EngageBotSessionDao,
    offerRepository: OfferStorePort,
) : EngageBotSessionLifecycle(offerRepository) {

    override suspend fun persistStart(session: EngageBotSession) {
        engageBotSessionDao.startSession(session.toEntity())
    }

    override suspend fun persistEnd(customer: TransactionParty) {
        engageBotSessionDao.endSession(customer.engageBotSessionId())
    }

    override suspend fun persistDelete(customer: TransactionParty) {
        engageBotSessionDao.deleteSessionForCustomer(customer.engageBotSessionId())
    }

    override suspend fun persistIncrementInvalidAttempt(customer: TransactionParty, time: Long) {
        engageBotSessionDao.incrementInvalidAttempt(
            customerId = customer.engageBotSessionId(),
            time = time,
        )
    }

    override suspend fun loadActiveSession(customer: TransactionParty): EngageBotSession? {
        throw UnsupportedOperationException(
            "Hydration requires transaction and customer resolution; override in app lifecycle.",
        )
    }

    override suspend fun hasActiveSession(customer: TransactionParty): Boolean =
        engageBotSessionDao.hasActiveSession(customer.engageBotSessionId())
}
