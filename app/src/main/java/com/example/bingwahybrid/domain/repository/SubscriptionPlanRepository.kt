package com.example.bingwahybrid.domain.repository

import com.example.bingwahybrid.domain.enums.SubscriptionType
import com.example.bingwahybrid.data.remote.api.response.RedeemCouponResult
import com.example.bingwahybrid.domain.model.SubscriptionPackage
import com.example.bingwahybrid.domain.model.SubscriptionPlan
import kotlinx.coroutines.flow.StateFlow

interface SubscriptionPlanRepository {
    val activePlansFlow: StateFlow<List<SubscriptionPlan>>
    suspend fun addSubscription(subscriptionPackage: SubscriptionPackage)
    suspend fun syncActiveSubscriptions()
    suspend fun getAllPlans(): List<SubscriptionPlan>
    suspend fun decrementTokens(tokens: Int)
    suspend fun hasActivePlan(): Boolean
    suspend fun cleanupExpiredSubscriptions()
    suspend fun clearSubscriptions()
    suspend fun redeemCoupon(couponCode: String, featureCode: String): RedeemCouponResult
    suspend fun incrementSubscriptionLimit(type: SubscriptionType, limit: Long)
}