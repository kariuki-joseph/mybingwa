package com.example.bingwahybrid.domain.usecase

import android.util.Log
import com.example.bingwahybrid.domain.model.SubscriptionPackage
import com.example.bingwahybrid.domain.repository.SubscriptionPlanRepository
import javax.inject.Inject

private const val TAG = "AddSubscriptionUseCase"

class AddSubscriptionUseCase @Inject constructor(
    private val subscriptionPlanRepository: SubscriptionPlanRepository,
) {
    suspend operator fun invoke(subscriptionPackage: SubscriptionPackage) {
        try {
            subscriptionPlanRepository.cleanupExpiredSubscriptions()
            subscriptionPlanRepository.addSubscription(subscriptionPackage)
            subscriptionPlanRepository.postSubscriptionPayment(subscriptionPackage)
        } catch (e: Exception) {
            Log.e(TAG, e.message.toString())
            throw e
        }
    }
}