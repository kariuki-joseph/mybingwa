package com.example.bingwahybrid.domain.usecase.subscriptions

import android.util.Log
import com.example.bingwahybrid.domain.model.SubscriptionPackage
import com.example.bingwahybrid.domain.repository.SubscriptionPackageRepository
import javax.inject.Inject

private const val TAG = "SubscribeToPackageUseCase"

class SubscribeToPackageUseCase @Inject constructor(
    private val subscriptionPackageRepository: SubscriptionPackageRepository,
) {
    suspend operator fun invoke(subscriptionPackage: SubscriptionPackage, mpesaNumber: String) {
        try {
            val expiryTime = subscriptionPackageRepository.subscribeToPackage(subscriptionPackage, mpesaNumber)
            subscriptionPackageRepository.updateActiveSubscription(
                subscriptionPackage.copy(limit = expiryTime)
            )
        } catch (e: Exception) {
            Log.e(TAG, e.message.toString())
            e.printStackTrace()
            throw e
        }
    }
}