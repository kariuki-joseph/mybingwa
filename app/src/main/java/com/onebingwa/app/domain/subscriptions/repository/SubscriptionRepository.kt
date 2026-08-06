package com.onebingwa.app.domain.subscriptions.repository

import com.onebingwa.app.data.remote.api.response.RedeemCouponResult
import com.onebingwa.app.domain.enums.SubscriptionType
import com.onebingwa.app.domain.features.model.Feature
import com.onebingwa.app.domain.features.model.FeaturePass
import com.onebingwa.app.domain.subscriptions.model.Subscription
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