package com.onebingwa.app.data.subscriptions.repository

import android.util.Log
import com.onebingwa.app.data.local.dao.SubscriptionPackageDao
import com.onebingwa.app.data.local.entity.SubscriptionPackageEntity
import com.onebingwa.app.data.mappers.toApiError
import com.onebingwa.app.data.features.mappers.toDomain
import com.onebingwa.app.data.devices.mappers.toDomain
import com.onebingwa.app.data.auth.mappers.toDomain
import com.onebingwa.app.data.auth.mappers.toEntity
import com.onebingwa.app.data.mappers.toDomain
import com.onebingwa.app.data.mappers.toEntity
import com.onebingwa.app.offers.infrastructure.mapper.toDomain
import com.onebingwa.app.offers.infrastructure.mapper.toEntity
import com.onebingwa.app.data.remote.api.ApiService
import com.onebingwa.app.domain.model.SubscriptionPackage
import com.onebingwa.app.domain.subscriptions.repository.SubscriptionPackageRepository
import java.util.UUID

private const val TAG = "SubscriptionRepositoryImpl"

class SubscriptionPackageRepositoryImpl(
    private val subscriptionPackageDao: SubscriptionPackageDao,
    private val apiService: ApiService,
) : SubscriptionPackageRepository {
    override suspend fun getSubscriptions(): List<SubscriptionPackage> {
        try {
            val response = apiService.getSubscriptionPackages()
            if (!response.isSuccessful) {
                val errorMessage = response.errorBody().toApiError()?.message
                throw Exception(errorMessage ?: "Error fetching subscription packages")
            }
            if (response.body() == null) {
                throw Exception("Empty body for subscriptions received. Please try again")
            }
            val subscriptions: List<SubscriptionPackageEntity>? =
                response.body()?.data?.map { it.toEntity() }
            subscriptionPackageDao.deleteAllSubscriptionPackages()

            subscriptions?.forEach { sub ->
                subscriptionPackageDao.insert(sub)
            }

            return subscriptionPackageDao.getAllSubscriptionPackages().map { it.toDomain() }
        } catch (e: Exception) {
            Log.e(TAG, e.message.toString())
            throw e
        }
    }

    override suspend fun getSubscription(subscriptionId: UUID): SubscriptionPackage? {
        try {
            return subscriptionPackageDao.getSubscriptionById(subscriptionId)?.toDomain()
        } catch (e: Exception) {
            Log.e(TAG, e.message.toString())
            throw e
        }
    }
}
