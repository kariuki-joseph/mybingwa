package com.onebingwa.app.subscriptions.infrastructure.stub

import com.onebingwa.app.subscriptions.domain.model.Subscription
import com.onebingwa.app.subscriptions.domain.repository.SubscriptionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Temporary no-op binding while local subscription persistence is removed.
 * Keeps Hilt/callers compiling until a remote adapter is wired.
 */
@Singleton
class NoOpSubscriptionRepository @Inject constructor() : SubscriptionRepository {
    override val activePlansFlow: Flow<List<Subscription>> = flowOf(emptyList())

    override suspend fun getActiveSubscriptions(): List<Subscription> = emptyList()

    override suspend fun decrementTokens(count: Int) = Unit

    override suspend fun clearSubscriptions() = Unit
}
