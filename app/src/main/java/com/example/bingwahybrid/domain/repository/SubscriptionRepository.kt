package com.example.bingwahybrid.domain.repository

import com.example.bingwahybrid.domain.model.Subscription
import java.util.UUID

interface SubscriptionRepository {
    suspend fun getSubscriptions(): List<Subscription>
    suspend fun getActiveSubscriptions(): List<Subscription>
    suspend fun getSubscriptionExpiryTime(): Long
    suspend fun addSubscription(subscription: Subscription)
    suspend fun getSubscription(subscriptionId: UUID): Subscription?
    suspend fun subscribeToPackage(subscription: Subscription, mpesaNumber: String): Long
    suspend fun updateActiveSubscription(subscription: Subscription?)
}