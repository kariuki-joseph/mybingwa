package com.example.bingwahybrid.data.repository

import android.os.Build
import android.util.Log
import com.example.bingwahybrid.data.local.dao.SubscriptionPlanDao
import com.example.bingwahybrid.data.local.entity.SubscriptionPlanEntity
import com.example.bingwahybrid.data.mappers.toApiError
import com.example.bingwahybrid.data.mappers.toDomain
import com.example.bingwahybrid.data.remote.api.ApiService
import com.example.bingwahybrid.data.remote.api.request.SubscriptionRequest
import com.example.bingwahybrid.data.remote.api.request.SyncSubscriptionRequest
import com.example.bingwahybrid.data.remote.api.request.RedeemCouponRequest
import com.example.bingwahybrid.domain.enums.AccountHealthStatus
import com.example.bingwahybrid.domain.enums.AppSetting
import com.example.bingwahybrid.domain.enums.SubscriptionType
import com.example.bingwahybrid.domain.model.AccountHealth
import com.example.bingwahybrid.domain.model.SubscriptionPackage
import com.example.bingwahybrid.domain.model.SubscriptionPlan
import com.example.bingwahybrid.domain.model.isExpired
import com.example.bingwahybrid.data.remote.api.response.RedeemCouponResult
import com.example.bingwahybrid.domain.repository.AccountHealthRepository
import com.example.bingwahybrid.domain.repository.SettingsRepository
import com.example.bingwahybrid.domain.repository.SubscriptionPlanRepository
import com.example.bingwahybrid.domain.utils.Constants
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.util.UUID
import javax.inject.Inject
import com.example.bingwahybrid.domain.utils.DeviceUtils

private const val TAG = "SubscriptionPlanRepositoryImpl"

class SubscriptionPlanRepositoryImpl @Inject constructor(
    private val apiService: ApiService,
    private val subscriptionPlanDao: SubscriptionPlanDao,
    private val settingsRepository: SettingsRepository,
    private val accountHealthRepository: AccountHealthRepository,
) : SubscriptionPlanRepository {
    private val _activePlansFlow = MutableStateFlow<List<SubscriptionPlan>>(emptyList())
    override val activePlansFlow: StateFlow<List<SubscriptionPlan>> = _activePlansFlow

    override suspend fun getAllPlans(): List<SubscriptionPlan> {
        try {
            val plans = subscriptionPlanDao.getAllPlans().map { it.toDomain() }
            _activePlansFlow.emit(plans)
            return plans
        } catch (e: Exception) {
            Log.e(TAG, "getAllPlans: ", e)
            throw e
        }
    }

    override suspend fun decrementTokens(tokens: Int) {
        try {
            val plan = subscriptionPlanDao.getByType(SubscriptionType.LIMITED.name)
            if (plan != null) {
                val updatedPlan = plan.copy(limit = plan.limit - tokens)
                subscriptionPlanDao.updatePlan(updatedPlan)

                val updatedPlans = subscriptionPlanDao.getAllPlans().map { it.toDomain() }
                _activePlansFlow.emit(updatedPlans)
            }
        } catch (e: Exception) {
            Log.e(TAG, e.toString())
            throw e
        }
    }

    override suspend fun hasActivePlan(): Boolean {
        return try {
            val plans = subscriptionPlanDao.getAllPlans().map { it.toDomain() }
            plans.any { !it.isExpired() }
        } catch (e: Exception) {
            Log.e(TAG, "hasActivePlan: ", e)
            false
        }
    }

    override suspend fun cleanupExpiredSubscriptions() {
        try {
            val allPlans = subscriptionPlanDao.getAllPlans().map { it.toDomain() }
            val expiredPlans = allPlans.filter { it.isExpired() }

            expiredPlans.forEach { expiredPlan ->
                subscriptionPlanDao.getByType(expiredPlan.type.name)?.let {
                    subscriptionPlanDao.deletePlan(it)
                }
            }

            val updatedPlans = subscriptionPlanDao.getAllPlans().map { it.toDomain() }
            _activePlansFlow.emit(updatedPlans)

            Log.d(TAG, "Expired subscriptions cleaned up: ${expiredPlans.map { it.type }}")
        } catch (e: Exception) {
            Log.e(TAG, "Error cleaning up expired subscriptions: ", e)
        }
    }

    override suspend fun clearSubscriptions() {
        try {
            subscriptionPlanDao.deleteAllPlans()
            getAllPlans()
        } catch (e: Exception) {
            Log.e(TAG, "Error clearing subscriptions: ", e)
        }
    }


    override suspend fun addSubscription(subscriptionPackage: SubscriptionPackage) {
        try {
            val plan = subscriptionPlanDao.getByType(subscriptionPackage.type.name)
            val connectId = settingsRepository.getSetting(AppSetting.APP_CONNECT_ID)
            val appVersion = Constants.APP_VERSION
            val osVersion = Build.VERSION.RELEASE
            val deviceModel = DeviceUtils.getDeviceModel()

            val subscriptionRequest = SubscriptionRequest(
                packageId = subscriptionPackage.id.toString(),
                currentLimit = plan?.limit ?: 0,
                connectId = connectId,
                appVersion = appVersion,
                osVersion = osVersion,
                deviceModel = deviceModel
            )

            val response = apiService.requestNewSubscription(subscriptionRequest)

            if (!response.isSuccessful) {
                val errorMessage = response.errorBody()?.toApiError()?.message
                throw Exception(errorMessage ?: "Error renewing your subscription")
            }

            val subscriptionResponse = response.body()?.data
                ?: throw Exception("Received empty response while renewing your subscription")

            val subscriptionPlan = SubscriptionPlanEntity(
                type = subscriptionPackage.type.name,
                subscriptionPackageId = subscriptionPackage.id,
                limit = subscriptionResponse.newLimit
            )

            subscriptionPlanDao.upsert(subscriptionPlan)

            val accountHealth = AccountHealth(
                healthStatus = AccountHealthStatus.HEALTHY,
                serverTime = subscriptionResponse.serverTime,
                localTime = System.currentTimeMillis(),
                lastCheckedAt = System.currentTimeMillis(),
            )
            accountHealthRepository.saveAccountHealth(accountHealth)

            val updatedPlans = subscriptionPlanDao.getAllPlans().map { it.toDomain() }
            _activePlansFlow.emit(updatedPlans)
        } catch (e: Exception) {
            Log.e(TAG, "subscribeToPackage: ", e)
            throw e
        }
    }

    override suspend fun syncActiveSubscriptions() {
        try {
            val currentPlans = subscriptionPlanDao.getAllPlans()
            currentPlans.forEach { plan ->
                val request = SyncSubscriptionRequest(
                    packageType = SubscriptionType.valueOf(plan.type),
                    limit = plan.limit,
                )
                val response = apiService.syncSubscriptionPlan(request)
                if (!response.isSuccessful) {
                    val errorMessage = response.errorBody()?.toApiError()?.message
                        ?: "Unknown error syncing subscription plan"
                    throw Exception(errorMessage)
                }
                Log.d(TAG, "Subscription plan synced successfully for: ${plan.type}")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error while syncing subscription plan: ", e)
            throw e
        }
    }

    override suspend fun redeemCoupon(couponCode: String, featureCode: String): RedeemCouponResult {
        val request = RedeemCouponRequest(couponCode, featureCode)
        val response = apiService.redeemCoupon(request)
        if (!response.isSuccessful) {
            val errorMessage = response.errorBody()?.toApiError()?.message
            throw Exception(errorMessage ?: "Error redeeming coupon")
        }

        return response.body()?.data ?: throw Exception("Empty response from redeem coupon API")
    }

    override suspend fun incrementSubscriptionLimit(type: SubscriptionType, limit: Long) {
        val entity = subscriptionPlanDao.getByType(type.name)
        if (entity != null) {
            val updatedEntity = entity.copy(limit = entity.limit + limit)
            subscriptionPlanDao.updatePlan(updatedEntity)
        } else {
            // Insert a new plan if none exists
            val newLimit: Long = System.currentTimeMillis()+limit

            val newEntity = SubscriptionPlanEntity(
                type = type.name,
                subscriptionPackageId = UUID.randomUUID(),
                limit = newLimit
            )
            subscriptionPlanDao.upsert(newEntity)
        }

        val updatedPlans = subscriptionPlanDao.getAllPlans().map { it.toDomain() }
        _activePlansFlow.emit(updatedPlans)
    }
}