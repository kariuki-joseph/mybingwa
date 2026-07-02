package com.example.bingwahybrid.domain.subscriptions.repository

import com.example.bingwahybrid.domain.features.model.Feature
import com.example.bingwahybrid.domain.features.model.FeaturePass
import com.example.bingwahybrid.domain.model.SubscriptionPackage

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