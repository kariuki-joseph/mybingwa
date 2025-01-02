package com.example.bingwahybrid.domain.usecase

import com.example.bingwahybrid.domain.model.SubscriptionPackage
import com.example.bingwahybrid.domain.repository.SubscriptionPackageRepository
import javax.inject.Inject

class AddSubscriptionUseCase @Inject constructor(
    private val subscriptionPackageRepository: SubscriptionPackageRepository
) {
    suspend operator fun invoke(subscriptionPackage: SubscriptionPackage){
        subscriptionPackageRepository.addSubscription(subscriptionPackage)
    }
}