package com.example.bingwahybrid.domain.subscriptions.repository

import com.example.bingwahybrid.domain.model.SubscriptionPackage
import java.util.UUID

interface SubscriptionPackageRepository {
    suspend fun getSubscriptions(): List<SubscriptionPackage>
    suspend fun getSubscription(subscriptionId: UUID): SubscriptionPackage?
}