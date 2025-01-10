package com.example.bingwahybrid.data.repository

import android.util.Log
import com.example.bingwahybrid.data.local.dao.SubscriptionPlanDao
import com.example.bingwahybrid.data.mappers.toDomain
import com.example.bingwahybrid.domain.enums.SubscriptionType
import com.example.bingwahybrid.domain.model.SubscriptionPackage
import com.example.bingwahybrid.domain.model.SubscriptionPlan
import com.example.bingwahybrid.domain.repository.SubscriptionPlanRepository
import javax.inject.Inject

private const val TAG = "SubscriptionPlanRepositoryImpl"
class SubscriptionPlanRepositoryImpl @Inject constructor(
    private val subscriptionPlanDao: SubscriptionPlanDao
): SubscriptionPlanRepository {
    override suspend fun getActivePlans(): List<SubscriptionPlan> {
        try {
            return subscriptionPlanDao.getAllPlans().map { it.toDomain() }
        } catch (e: Exception){
            Log.e(TAG, "getActivePlans: ", e)
            throw e
        }
    }

    override suspend fun subscribeToPackage(subscriptionPackage: SubscriptionPackage) {
        try {
            val plan = subscriptionPlanDao.getByType(subscriptionPackage.type.name)

        } catch (e: Exception){
            Log.e(TAG, "subscribeToPackage: ", e)
            throw e
        }
    }
}