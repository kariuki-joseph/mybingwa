package com.onebingwa.app.domain.usecase.subscriptions

import com.onebingwa.app.domain.model.SubscriptionPackage
import com.onebingwa.app.domain.subscriptions.repository.SubscriptionPackageRepository
import java.util.UUID
import javax.inject.Inject

class GetSubscriptionPackageUseCase @Inject constructor(
    private val subscriptionPackageRepository: SubscriptionPackageRepository,
) {
    suspend operator fun invoke(subscriptionId: UUID): SubscriptionPackage? {
        return subscriptionPackageRepository.getSubscription(subscriptionId)
    }
}