package com.example.bingwahybrid.infrastructure.accountHealth.workers.managers

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.example.bingwahybrid.infrastructure.accountHealth.workers.AccountHealthCheckWorker
import java.util.concurrent.TimeUnit

object AccountHealthCheckWorkManager {
    fun scheduleAccountHealthCheckWorker(context: Context) {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val updateRequest = PeriodicWorkRequestBuilder<AccountHealthCheckWorker>(
            20,
            TimeUnit.MINUTES
        )
            .setConstraints(constraints)
            .build()

        WorkManager.Companion.getInstance(context).enqueueUniquePeriodicWork(
            "AccountHealthCheckWork",
            ExistingPeriodicWorkPolicy.CANCEL_AND_REENQUEUE,
            updateRequest
        )
    }
}