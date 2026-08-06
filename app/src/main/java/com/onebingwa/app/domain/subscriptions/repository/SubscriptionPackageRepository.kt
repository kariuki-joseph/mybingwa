package com.onebingwa.app.domain.subscriptions.repository

import com.onebingwa.app.domain.model.SubscriptionPackage
import java.util.UUID

interface SubscriptionPackageRepository {
    suspend fun getSubscriptions(): List<SubscriptionPackage>
    suspend fun getSubscription(subscriptionId: UUID): SubscriptionPackage?
}