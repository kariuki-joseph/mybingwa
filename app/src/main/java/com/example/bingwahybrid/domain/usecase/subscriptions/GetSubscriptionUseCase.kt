package com.example.bingwahybrid.domain.usecase.subscriptions

import com.example.bingwahybrid.domain.model.Subscription
import com.example.bingwahybrid.domain.repository.SubscriptionRepository
import java.util.UUID
import javax.inject.Inject

class GetSubscriptionUseCase @Inject constructor(
    private val subscriptionRepository: SubscriptionRepository,
) {
    suspend operator fun invoke(subscriptionId: UUID): Subscription? {
        return subscriptionRepository.getSubscription(subscriptionId)
    }
}