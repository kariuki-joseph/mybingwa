package com.example.bingwahybrid.domain.repository

import com.example.bingwahybrid.domain.model.SubscriptionPackage
import java.util.UUID

interface SubscriptionPackageRepository {
    suspend fun addSubscription(subscriptionPackage: SubscriptionPackage)
    suspend fun getSubscriptions(): List<SubscriptionPackage>
    suspend fun getSubscription(subscriptionId: UUID): SubscriptionPackage?
}