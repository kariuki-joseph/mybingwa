package com.example.bingwahybrid.domain.repository

import com.example.bingwahybrid.domain.model.SubscriptionPlan

interface SubscriptionPlanRepository {
    suspend fun getActivePlans(): List<SubscriptionPlan>
    suspend fun updateSubscriptionPlan(subscriptionPlan: SubscriptionPlan)
}