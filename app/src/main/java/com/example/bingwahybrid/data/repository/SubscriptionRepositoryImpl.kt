package com.example.bingwahybrid.data.repository

import android.util.Log
import com.example.bingwahybrid.data.local.dao.PrefsDao
import com.example.bingwahybrid.data.local.dao.SubscriptionDao
import com.example.bingwahybrid.data.local.entity.PrefEntity
import com.example.bingwahybrid.data.local.entity.SubscriptionEntity
import com.example.bingwahybrid.data.mappers.toApiError
import com.example.bingwahybrid.data.mappers.toDomain
import com.example.bingwahybrid.data.mappers.toEntity
import com.example.bingwahybrid.data.remote.api.ApiService
import com.example.bingwahybrid.data.remote.api.request.NewSubscriptionRequest
import com.example.bingwahybrid.domain.model.Subscription
import com.example.bingwahybrid.domain.repository.SubscriptionRepository
import com.example.bingwahybrid.domain.utils.Constants
import java.util.UUID

private const val TAG = "SubscriptionRepositoryImpl"

class SubscriptionRepositoryImpl(
    private val subscriptionDao: SubscriptionDao,
    private val apiService: ApiService,
    private val prefsDao: PrefsDao,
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

    override suspend fun getActiveSubscriptions(): List<Subscription> {
        try {
            return subscriptionDao.getActiveSubscriptions().map { it.toDomain() }
        } catch (e: Exception) {
            Log.e(TAG, e.message.toString())
            throw e
        }
    }

    override suspend fun getSubscriptionExpiryTime(): Long {
        try {
            val response = apiService.getActiveSubscription()

            if (!response.isSuccessful) {
                val errorMessage = response.errorBody()?.toApiError()?.message
                    ?: "Error getting active subscription"
                throw Exception(errorMessage)
            }

            val expiryTime = response.body()?.data?.expiryTime
                ?: System.currentTimeMillis()

            val expiryTimeSetting =
                PrefEntity(Constants.KEY_SUBSCRIPTION_EXPIRY_TIME, expiryTime.toString())
            prefsDao.set(expiryTimeSetting)

            Log.d(TAG, "Subscription expiry time fetched: $expiryTime")
            return expiryTime
        } catch (e: Exception) {
            Log.e(
                TAG,
                "Error fetching subscription expiry time, falling back to local settings: ${e.message}"
            )

            val localExpiryTimeSetting = prefsDao.getSetting(Constants.KEY_SUBSCRIPTION_EXPIRY_TIME)
            return if (localExpiryTimeSetting == null) {
                Log.d(TAG, "No local expiry time found, using current time as fallback")
                System.currentTimeMillis()
            } else {
                Log.d(TAG, "Using local expiry time: ${localExpiryTimeSetting.value}")
                localExpiryTimeSetting.value.toLong()
            }
        }
    }

    override suspend fun addSubscription(subscription: Subscription) {
        try {
            val currentExpiryTime =
                prefsDao.getSetting(Constants.KEY_SUBSCRIPTION_EXPIRY_TIME)?.value?.toLong()
                    ?: System.currentTimeMillis()

            val addedTime = subscription.duration * 60 * 60 * 1000L
            val updatedExpiryTime = currentExpiryTime + addedTime

            val updatedSubscription = subscription.copy(
                isSubscribed = true,
                expiryTime = updatedExpiryTime
            )
            subscriptionDao.update(updatedSubscription.toEntity())

            val expiryTimeSetting =
                PrefEntity(Constants.KEY_SUBSCRIPTION_EXPIRY_TIME, updatedExpiryTime.toString())
            prefsDao.set(expiryTimeSetting)

            Log.d(
                TAG,
                "Subscription added successfully: $updatedSubscription. Subscription expiry time updated to $updatedExpiryTime."
            )
        } catch (e: Exception) {
            Log.e(TAG, "Error adding subscription: ${e.message}")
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

    override suspend fun subscribeToPackage(
        subscription: Subscription,
        mpesaNumber: String,
    ): Long {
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