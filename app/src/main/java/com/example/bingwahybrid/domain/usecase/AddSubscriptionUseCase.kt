package com.example.bingwahybrid.domain.usecase

import com.example.bingwahybrid.domain.model.Subscription
import com.example.bingwahybrid.domain.repository.SubscriptionRepository
import javax.inject.Inject

class AddSubscriptionUseCase @Inject constructor(
    private val subscriptionRepository: SubscriptionRepository
) {
    suspend operator fun invoke(subscription: Subscription){
        subscriptionRepository.addSubscription(subscription)
    }
}