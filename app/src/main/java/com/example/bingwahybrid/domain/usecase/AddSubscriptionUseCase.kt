package com.example.bingwahybrid.domain.usecase

import android.content.Context
import android.util.Log
import androidx.work.Constraints
import androidx.work.Data
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.example.bingwahybrid.domain.model.SubscriptionPackage
import com.example.bingwahybrid.domain.repository.SubscriptionPlanRepository
import com.example.bingwahybrid.domain.workers.SubscriptionUpdateWorker
import javax.inject.Inject

private const val TAG = "AddSubscriptionUseCase"

class AddSubscriptionUseCase @Inject constructor(
    private val subscriptionPlanRepository: SubscriptionPlanRepository,
    private val context: Context,
) {
    suspend operator fun invoke(subscriptionPackage: SubscriptionPackage) {
        try {
            subscriptionPlanRepository.addSubscription(subscriptionPackage)
            scheduleSubscriptionUpdateWork(subscriptionPackage.id.toString())
        } catch (e: Exception) {
            Log.e(TAG, e.message.toString())
            throw e
        }
    }

    private fun scheduleSubscriptionUpdateWork(packageId: String) {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val inputData = Data.Builder()
            .putString(SubscriptionUpdateWorker.KEY_PACKAGE_ID, packageId)
            .build()

        val workRequest = OneTimeWorkRequestBuilder<SubscriptionUpdateWorker>()
            .setConstraints(constraints)
            .setInputData(inputData)
            .build()

        WorkManager.getInstance(context).enqueue(workRequest)
        Log.d(TAG, "Subscription update worker enqueued for packageId: $packageId")
    }
}