package com.example.bingwahybrid.data.repository

import com.example.bingwahybrid.data.local.dao.SubscriptionDao
import com.example.bingwahybrid.domain.model.Subscription
import com.example.bingwahybrid.data.local.entity.SubscriptionEntity
import com.example.bingwahybrid.data.mappers.toDomain
import com.example.bingwahybrid.domain.repository.SubscriptionRepository
import java.util.UUID

class SubscriptionRepositoryImpl(
    private val subscriptionDao: SubscriptionDao,
) : SubscriptionRepository {
    override suspend fun getSubscriptionPlans(): List<Subscription> {
        val subscriptions = subscriptionDao.getAllSubscriptions()
        if (subscriptions.isEmpty() || subscriptions.size < 3) {
            fakeSubscriptionPlans().forEach {
                subscriptionDao.insert(it)
            }
        }
        return subscriptionDao.getAllSubscriptions().map { it.toDomain() }
    }

    override suspend fun getActiveSubscriptionPlan(): Subscription? {
        return subscriptionDao.getActiveSubscription()?.toDomain()
    }

    override suspend fun setSubscriptionPlan(subscriptionPlan: Subscription) {
        subscriptionDao.getActiveSubscription()?.let {
            subscriptionDao.updateSubscriptionStatus(it.id, false)
        }
        subscriptionDao.getSubscriptionById(subscriptionPlan.id)?.let {
            subscriptionDao.updateSubscriptionStatus(
                subscriptionPlan.id,
                subscriptionPlan.isSubscribed
            )
        }
    }

    override suspend fun updateSubscriptionExpiryTime(expiryTime: Long) {
        subscriptionDao.getActiveSubscription()?.let {
            subscriptionDao.updateSubscriptionExpiryTime(it.id, expiryTime)
        }
    }

    private fun fakeSubscriptionPlans(): List<SubscriptionEntity> {
        return listOf(
            SubscriptionEntity(
                id = UUID.randomUUID(),
                name = "Daily Plan",
                price = 100,
                description = "",
                isSubscribed = false,
                expiryTime = null
            ),
            SubscriptionEntity(
                id = UUID.randomUUID(),
                name = "Weekly Plan",
                price = 200,
                description = "Save KES 20 /-",
                isSubscribed = false,
                expiryTime = null
            ),
            SubscriptionEntity(
                id = UUID.randomUUID(),
                name = "Monthly Plan",
                price = 300,
                description = "Save KES 50 /-",
                isSubscribed = false,
                expiryTime = null
            )
        )
    }
}