package com.onebingwa.app.domain.subscriptions.repository

import com.onebingwa.app.domain.features.model.Feature
import com.onebingwa.app.domain.features.model.FeaturePass
import com.onebingwa.app.domain.model.SubscriptionPackage

interface PaymentRepository {
    fun setSubscription(subscriptionPackage: SubscriptionPackage)
    fun getSubscription(): SubscriptionPackage?
    suspend fun getAdminSubscriptionNumber(): String
    suspend fun getAdminSiteLinkNumber(): String?
    fun setSelectedFeaturePass(featurePass: FeaturePass?)
    fun getSelectedFeaturePass(): FeaturePass?
    fun setSelectedFeature(feature: Feature?)
    fun getSelectedFeature(): Feature?
}