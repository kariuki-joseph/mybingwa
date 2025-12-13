package com.example.bingwahybrid.domain.subscriptions.repository

import com.example.bingwahybrid.data.remote.api.response.RedeemCouponResult
import com.example.bingwahybrid.domain.enums.SubscriptionType
import com.example.bingwahybrid.domain.features.model.Feature
import com.example.bingwahybrid.domain.features.model.FeaturePass
import com.example.bingwahybrid.domain.subscriptions.model.Subscription
import kotlinx.coroutines.flow.Flow

interface SubscriptionRepository {
    val activePlansFlow: Flow<List<Subscription>>
    suspend fun subscribe(feature: Feature, pass: FeaturePass): Subscription
    suspend fun getActiveSubscriptions(): List<Subscription>
    suspend fun redeemCoupon(couponCode: String, featureCode: String): RedeemCouponResult
    suspend fun decrementTokens(featureCode: String, count: Int)
    suspend fun hasSubscriptionForFeature(featureCode: String): Boolean
    suspend fun clearSubscriptions()
    suspend fun migrateExistingSubscription(type: SubscriptionType)
}