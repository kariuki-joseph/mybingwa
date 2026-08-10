package com.onebingwa.app.data.engagebot.lifecycle

import com.onebingwa.app.data.engagebot.dao.EngageBotSessionDao
import com.onebingwa.app.data.engagebot.mappers.toEntity
import com.onebingwa.app.domain.customers.model.Customer
import com.onebingwa.app.domain.engagebot.lifecycle.EngageBotSessionLifecycle
import com.onebingwa.app.domain.engagebot.model.EngageBotSession
import com.onebingwa.app.offers.domain.port.outbound.OfferStorePort
import javax.inject.Inject

open class RoomEngageBotSessionLifecycle @Inject constructor(
    protected val engageBotSessionDao: EngageBotSessionDao,
    offerRepository: OfferStorePort,
) : EngageBotSessionLifecycle(offerRepository) {

    override suspend fun persistStart(session: EngageBotSession) {
        engageBotSessionDao.startSession(session.toEntity())
    }

    override suspend fun persistEnd(customer: Customer) {
        engageBotSessionDao.endSession(customer.engageBotSessionId())
    }

    override suspend fun persistDelete(customer: Customer) {
        engageBotSessionDao.deleteSessionForCustomer(customer.engageBotSessionId())
    }

    override suspend fun persistIncrementInvalidAttempt(customer: Customer, time: Long) {
        engageBotSessionDao.incrementInvalidAttempt(
            customerId = customer.engageBotSessionId(),
            time = time,
        )
    }

    override suspend fun loadActiveSession(customer: Customer): EngageBotSession? {
        throw UnsupportedOperationException(
            "Hydration requires transaction and customer resolution; override in app lifecycle.",
        )
    }

    override suspend fun hasActiveSession(customer: Customer): Boolean =
        engageBotSessionDao.hasActiveSession(customer.engageBotSessionId())
}
