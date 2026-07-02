package com.example.bingwahybrid.data.subscriptions.repository

import android.util.Log
import com.example.bingwahybrid.data.local.dao.SubscriptionPackageDao
import com.example.bingwahybrid.data.local.entity.SubscriptionPackageEntity
import com.example.bingwahybrid.data.mappers.toApiError
import com.example.bingwahybrid.data.features.mappers.toDomain
import com.example.bingwahybrid.data.devices.mappers.toDomain
import com.example.bingwahybrid.data.auth.mappers.toDomain
import com.example.bingwahybrid.data.auth.mappers.toEntity
import com.example.bingwahybrid.data.mappers.toDomain
import com.example.bingwahybrid.data.mappers.toEntity
import com.example.bingwahybrid.data.offers.mappers.toDomain
import com.example.bingwahybrid.data.offers.mappers.toEntity
import com.example.bingwahybrid.data.remote.api.ApiService
import com.example.bingwahybrid.domain.model.SubscriptionPackage
import com.example.bingwahybrid.domain.subscriptions.repository.SubscriptionPackageRepository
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
