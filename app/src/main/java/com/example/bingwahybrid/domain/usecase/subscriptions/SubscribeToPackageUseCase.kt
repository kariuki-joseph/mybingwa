package com.example.bingwahybrid.domain.usecase.subscriptions

import android.util.Log
import com.example.bingwahybrid.domain.model.Subscription
import com.example.bingwahybrid.domain.repository.SubscriptionRepository
import javax.inject.Inject

private const val TAG = "SubscribeToPackageUseCase"

class SubscribeToPackageUseCase @Inject constructor(
    private val subscriptionRepository: SubscriptionRepository,
) {
    suspend operator fun invoke(subscription: Subscription, mpesaNumber: String) {
        try {
            val expiryTime = subscriptionRepository.subscribeToPackage(subscription, mpesaNumber)
            subscriptionRepository.updateActiveSubscription(
                subscription.copy(expiryTime = expiryTime, isSubscribed = true)
            )
        } catch (e: Exception) {
            Log.e(TAG, e.message.toString())
            e.printStackTrace()
            throw e
        }
    }
}