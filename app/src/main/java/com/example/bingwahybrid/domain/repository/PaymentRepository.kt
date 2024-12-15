package com.example.bingwahybrid.domain.repository

import com.example.bingwahybrid.domain.model.Subscription

interface PaymentRepository {
    fun setSubscription(subscription: Subscription)
    fun getSubscription(): Subscription?
    suspend fun getAdminSubscriptionNumber(): String
    suspend fun setAdminPaymentPhoneNumber(phoneNumber: String)
}