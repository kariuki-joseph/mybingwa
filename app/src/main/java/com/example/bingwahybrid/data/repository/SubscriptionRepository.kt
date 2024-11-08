package com.example.bingwahybrid.data.repository

import com.example.bingwahybrid.data.model.Subscription

interface SubscriptionRepository {
    suspend fun getSubscriptionPlans(): List<Subscription>
    suspend fun getActiveSubscriptionPlan(): Subscription?
    suspend fun setSubscriptionPlan(subscriptionPlan: Subscription)
    suspend fun updateSubscriptionExpiryTime(expiryTime: Long)
}