package com.example.bingwahybrid.domain.repository

import com.example.bingwahybrid.domain.model.Subscription

interface SubscriptionRepository {
    suspend fun getSubscriptionPlans(): List<Subscription>
    suspend fun getActiveSubscriptionPlan(): Subscription?
    suspend fun setSubscriptionPlan(subscriptionPlan: Subscription)
    suspend fun updateSubscriptionExpiryTime(expiryTime: Long)
}