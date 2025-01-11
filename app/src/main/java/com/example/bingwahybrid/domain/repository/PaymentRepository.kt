package com.example.bingwahybrid.domain.repository

import com.example.bingwahybrid.domain.model.SubscriptionPackage

interface PaymentRepository {
    fun setSubscription(subscriptionPackage: SubscriptionPackage)
    fun getSubscription(): SubscriptionPackage?
    suspend fun getAdminSubscriptionNumber(): String
    suspend fun setAdminPaymentPhoneNumber(phoneNumber: String)
}