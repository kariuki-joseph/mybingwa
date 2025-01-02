package com.example.bingwahybrid.domain.repository

import com.example.bingwahybrid.domain.model.SubscriptionPackage
import java.util.UUID

interface SubscriptionPackageRepository {
    suspend fun getSubscriptions(): List<SubscriptionPackage>
    suspend fun getActiveSubscriptions(): List<SubscriptionPackage>
    suspend fun getSubscriptionExpiryTime(): Long
    suspend fun addSubscription(subscriptionPackage: SubscriptionPackage)
    suspend fun getSubscription(subscriptionId: UUID): SubscriptionPackage?
    suspend fun subscribeToPackage(subscriptionPackage: SubscriptionPackage, mpesaNumber: String): Long
    suspend fun updateActiveSubscription(subscriptionPackage: SubscriptionPackage?)
}