package com.example.bingwahybrid.infrastructure.subscriptions.workers.managers

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.example.bingwahybrid.infrastructure.subscriptions.workers.SubscriptionMigrationWorker

object SubscriptionMigrationWorkManager {
    private const val WORK_NAME = "SubscriptionMigrationWork"

    fun scheduleSubscriptionMigrationWorker(context: Context) {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val workRequest = OneTimeWorkRequestBuilder<SubscriptionMigrationWorker>()
            .setConstraints(constraints)
            .build()

        WorkManager.getInstance(context).enqueueUniqueWork(
            WORK_NAME,
            ExistingWorkPolicy.REPLACE,
            workRequest
        )
    }
}














