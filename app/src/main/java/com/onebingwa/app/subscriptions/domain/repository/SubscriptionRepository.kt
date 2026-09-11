package com.onebingwa.app.subscriptions.domain.repository

import com.onebingwa.app.subscriptions.domain.model.Subscription
import kotlinx.coroutines.flow.Flow

/**
 * App-level subscription plans (token/limit state). Feature-catalog purchase APIs were removed.
 */
interface SubscriptionRepository {
    val activePlansFlow: Flow<List<Subscription>>
    suspend fun getActiveSubscriptions(): List<Subscription>
    suspend fun decrementTokens(count: Int)
    suspend fun clearSubscriptions()
}
