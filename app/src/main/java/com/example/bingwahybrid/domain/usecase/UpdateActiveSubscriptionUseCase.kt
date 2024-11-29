package com.example.bingwahybrid.domain.usecase

import android.util.Log
import com.example.bingwahybrid.domain.repository.SubscriptionRepository
import javax.inject.Inject

private const val TAG = "UpdateActiveSubscriptionUseCase"

class UpdateActiveSubscriptionUseCase @Inject constructor(
    private val subscriptionRepository: SubscriptionRepository,
) {
    suspend operator fun invoke() {
        try {
            val activeSubscription = subscriptionRepository.getActiveSubscription()
            subscriptionRepository.updateActiveSubscription(activeSubscription)
        } catch (e: Exception) {
            Log.e(TAG, e.message.toString())
            throw e
        }
    }
}