package com.example.bingwahybrid.domain.workers

import android.content.Context
import androidx.work.*
import java.util.concurrent.TimeUnit

object SubscriptionUpdateWorkerManager {
    fun scheduleSubscriptionUpdateWorker(context: Context) {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val updateRequest = PeriodicWorkRequestBuilder<SubscriptionUpdateWorker>(
            20, TimeUnit.MINUTES
        )
            .setConstraints(constraints)
            .build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            "SubscriptionUpdateWorker",
            ExistingPeriodicWorkPolicy.KEEP,
            updateRequest
        )
    }
}
