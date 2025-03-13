package com.example.bingwahybrid.domain.repository

import com.example.bingwahybrid.domain.model.SubscriptionPackage
import com.example.bingwahybrid.domain.model.SubscriptionPlan
import kotlinx.coroutines.flow.StateFlow

interface SubscriptionPlanRepository {
    val activePlansFlow: StateFlow<List<SubscriptionPlan>>
    suspend fun addSubscription(subscriptionPackage: SubscriptionPackage)
    suspend fun postSubscriptionPayment(subscriptionPackage: SubscriptionPackage)
    suspend fun syncActiveSubscriptions()
    suspend fun getActivePlans(): List<SubscriptionPlan>
    suspend fun decrementTokens(tokens: Int)
    suspend fun hasActivePlan(): Boolean
    suspend fun cleanupExpiredSubscriptions()
}