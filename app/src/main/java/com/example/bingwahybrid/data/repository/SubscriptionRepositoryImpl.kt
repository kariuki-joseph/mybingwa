package com.example.bingwahybrid.data.repository

import android.util.Log
import com.example.bingwahybrid.data.local.dao.SubscriptionDao
import com.example.bingwahybrid.data.local.entity.SubscriptionEntity
import com.example.bingwahybrid.data.mappers.toApiError
import com.example.bingwahybrid.data.mappers.toDomain
import com.example.bingwahybrid.data.mappers.toEntity
import com.example.bingwahybrid.data.remote.api.ApiService
import com.example.bingwahybrid.data.remote.api.request.NewSubscriptionRequest
import com.example.bingwahybrid.domain.model.Subscription
import com.example.bingwahybrid.domain.repository.SubscriptionRepository
import java.util.UUID

private const val TAG = "SubscriptionRepositoryImpl"

class SubscriptionRepositoryImpl(
    private val subscriptionDao: SubscriptionDao,
    private val apiService: ApiService,
) : SubscriptionRepository {
    override suspend fun getSubscriptions(): List<Subscription> {
        try {
            val response = apiService.getSubscriptions()
            if (!response.isSuccessful) {
                val errorMessage = response.errorBody().toApiError()?.message
                throw Exception(errorMessage ?: "Error fetching subscription packages")
            }
            if (response.body() == null) {
                throw Exception("Empty body for subscriptions received. Please try again")
            }
            val subscriptions: List<SubscriptionEntity>? =
                response.body()?.data?.map { it.toEntity() }
            subscriptionDao.deleteAllSubscriptions()

            subscriptions?.forEach { sub ->
                subscriptionDao.insert(sub)
            }

            return subscriptionDao.getAllSubscriptions().map { it.toDomain() }
        } catch (e: Exception) {
            Log.e(TAG, e.message.toString())
            throw e
        }
    }

    override suspend fun getActiveSubscription(): Subscription? {
        try {
            val response = apiService.getActiveSubscription()
            if (!response.isSuccessful) {
                val errorMessage = response.errorBody().toApiError()?.message
                    ?: "Error getting active subscription"
                throw Exception(errorMessage)
            }

            val subscriptionId = response.body()?.data?.subscriptionId
            val expiryTime = response.body()?.data?.expiryTime
            if (subscriptionId == null || expiryTime == null) {
                return null
            }
            val subscription = subscriptionDao.getSubscriptionById(UUID.fromString(subscriptionId))
                ?: return null

            subscriptionDao.update(subscription.copy(
                    isSubscribed = true,
                    expiryTime = expiryTime
                ))
            return subscriptionDao.getActiveSubscription()?.toDomain()
        } catch (e: Exception) {
            Log.e(TAG, e.message.toString())
            throw e
        }
    }

    override suspend fun getSubscription(subscriptionId: UUID): Subscription? {
        try {
            return subscriptionDao.getSubscriptionById(subscriptionId)?.toDomain()
        } catch (e: Exception) {
            Log.e(TAG, e.message.toString())
            throw e
        }
    }

    override suspend fun subscribeToPackage(subscription: Subscription, mpesaNumber: String): Long {
        try {
            val request = NewSubscriptionRequest(
                phone = mpesaNumber,
                packageId = subscription.id.toString()
            )
            val response = apiService.subscribe(request)
            if (!response.isSuccessful) {
                val errorMessage = response.errorBody().toApiError()?.message
                    ?: "Unknown error subscribing to package"
                throw Exception(errorMessage)
            }
            return 1000 * 60 + System.currentTimeMillis()
        } catch (e: Exception) {
            Log.e(TAG, e.message.toString())
            throw e
        }
    }

    override suspend fun updateActiveSubscription(subscription: Subscription?) {
        try {
            if (subscription == null) {
                subscriptionDao.removeSubscription()
                return
            }
            subscriptionDao.update(
                subscription.toEntity().copy(isSubscribed = true)
            )
        } catch (e: Exception) {
            Log.e(TAG, e.message.toString())
            throw e
        }
    }
}