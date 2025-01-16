package com.example.bingwahybrid.domain.workers

import android.content.Context
import android.util.Log
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.bingwahybrid.data.di.WorkerEntryPoint
import com.example.bingwahybrid.domain.repository.SubscriptionPackageRepository
import com.example.bingwahybrid.domain.repository.SubscriptionPlanRepository
import dagger.assisted.AssistedInject
import dagger.hilt.android.EntryPointAccessors
import retrofit2.HttpException
import java.util.UUID

@HiltWorker
class SubscriptionUpdateWorker @AssistedInject constructor(
    context: Context,
    workerParams: WorkerParameters,
) : CoroutineWorker(context, workerParams) {

    private val subscriptionPlanRepository: SubscriptionPlanRepository
    private val subscriptionPackageRepository: SubscriptionPackageRepository

    init {
        val entryPoint = EntryPointAccessors.fromApplication(context, WorkerEntryPoint::class.java)
        subscriptionPlanRepository = entryPoint.subscriptionPlanRepository()
        subscriptionPackageRepository = entryPoint.subscriptionPackageRepository()
    }

    override suspend fun doWork(): Result {
        val packageId = inputData.getString(KEY_PACKAGE_ID)
            ?: return Result.failure()

        return try {
            val subscriptionPackage =
                subscriptionPackageRepository.getSubscription(UUID.fromString(packageId))
            if (subscriptionPackage == null) {
                Log.d(TAG, "Could not find the subscription with the given packageId: $packageId")
                return Result.failure()
            }
            subscriptionPlanRepository.syncActiveSubscriptionPlan(subscriptionPackage)
            Result.success()
        } catch (e: HttpException) {
            Log.e(TAG, "Network error: ${e.message()}")
            Result.retry()
        } catch (e: Exception) {
            Log.e(TAG, "Unexpected error: ${e.message}", e)
            Result.retry()
        }
    }

    companion object {
        private const val TAG = "SubscriptionUpdateWorker"
        const val KEY_PACKAGE_ID = "package_id"
    }
}