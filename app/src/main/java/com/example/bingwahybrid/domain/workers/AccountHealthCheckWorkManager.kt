package com.example.bingwahybrid.domain.workers

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

object AccountHealthCheckWorkManager {
    fun scheduleAccountHealthCheckWorker(context: Context) {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val updateRequest = PeriodicWorkRequestBuilder<AccountHealthCheckWorker>(45, TimeUnit.MINUTES)
            .setConstraints(constraints)
            .build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            "AccountHealthCheckWork",
            ExistingPeriodicWorkPolicy.CANCEL_AND_REENQUEUE,
            updateRequest
        )
    }
}