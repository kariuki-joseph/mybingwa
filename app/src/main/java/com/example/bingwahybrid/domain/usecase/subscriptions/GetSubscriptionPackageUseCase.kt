package com.example.bingwahybrid.domain.usecase.subscriptions

import com.example.bingwahybrid.domain.model.SubscriptionPackage
import com.example.bingwahybrid.domain.subscriptions.repository.SubscriptionPackageRepository
import java.util.UUID
import javax.inject.Inject

class GetSubscriptionPackageUseCase @Inject constructor(
    private val subscriptionPackageRepository: SubscriptionPackageRepository,
) {
    suspend operator fun invoke(subscriptionId: UUID): SubscriptionPackage? {
        return subscriptionPackageRepository.getSubscription(subscriptionId)
    }
}