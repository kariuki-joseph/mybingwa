package com.example.bingwahybrid.domain.usecase.subscriptions

import com.example.bingwahybrid.domain.model.Subscription
import com.example.bingwahybrid.domain.repository.SubscriptionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

class GetSubscriptionsUseCase @Inject constructor(
    private val subscriptionRepository: SubscriptionRepository
) {
    private val _subscriptions = MutableStateFlow<List<Subscription>>(emptyList())
    val subscriptions: StateFlow<List<Subscription>> get() = _subscriptions

    suspend operator fun invoke(): StateFlow<List<Subscription>>{
        val result = subscriptionRepository.getSubscriptions()
        _subscriptions.value = result
        return subscriptions
    }
}