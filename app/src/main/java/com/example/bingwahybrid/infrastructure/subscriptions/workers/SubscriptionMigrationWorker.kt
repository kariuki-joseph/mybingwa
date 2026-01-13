package com.example.bingwahybrid.infrastructure.subscriptions.workers

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.bingwahybrid.data.di.WorkerEntryPoint
import com.example.bingwahybrid.data.local.dao.SubscriptionPlanDao
import com.example.bingwahybrid.data.local.preferences.EncryptedPreferencesManager
import com.example.bingwahybrid.domain.enums.SubscriptionType
import com.example.bingwahybrid.domain.subscriptions.repository.SubscriptionRepository
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

private const val TAG = "SubscriptionMigrationWorker"
private const val MIGRATION_COMPLETE_KEY = "subscription_migration_complete"

class SubscriptionMigrationWorker @Inject constructor(
    @ApplicationContext context: Context,
    workerParams: WorkerParameters,
) : CoroutineWorker(context, workerParams) {
    private val subscriptionRepository: SubscriptionRepository
    private val subscriptionPlanDao: SubscriptionPlanDao
    private val encryptedPreferencesManager: EncryptedPreferencesManager

    init {
        val entryPoint = EntryPointAccessors.fromApplication(context, WorkerEntryPoint::class.java)
        subscriptionRepository = entryPoint.subscriptionRepository()
        subscriptionPlanDao = entryPoint.subscriptionPlanDao()
        encryptedPreferencesManager = entryPoint.encryptedPreferencesManager()
    }

    override suspend fun doWork(): Result {
        return withContext(Dispatchers.IO) {
            try {
                if (encryptedPreferencesManager.contains(MIGRATION_COMPLETE_KEY)) {
                    val migrationComplete =
                        encryptedPreferencesManager.getString(MIGRATION_COMPLETE_KEY)
                    if (migrationComplete == "true") {
                        return@withContext Result.success()
                    }
                }

                val allPlans = subscriptionPlanDao.getAllPlans()
                if (allPlans.isEmpty()) {
                    encryptedPreferencesManager.putString(MIGRATION_COMPLETE_KEY, "true")
                    return@withContext Result.success()
                }

                val limitedPlan = subscriptionPlanDao.getByType(SubscriptionType.LIMITED.name)
                if (limitedPlan != null) {
                    try {
                        subscriptionRepository.migrateExistingSubscription(SubscriptionType.LIMITED)
                    } catch (e: Exception) {
                    }
                }

                val unlimitedPlan = subscriptionPlanDao.getByType(SubscriptionType.UNLIMITED.name)
                if (unlimitedPlan != null) {
                    try {
                        subscriptionRepository.migrateExistingSubscription(SubscriptionType.UNLIMITED)
                    } catch (e: Exception) {
                        return@withContext Result.retry()
                    }
                }

                encryptedPreferencesManager.putString(MIGRATION_COMPLETE_KEY, "true")
                Result.success()
            } catch (e: Exception) {
                Result.failure()
            }
        }
    }
}













