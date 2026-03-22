package com.example.bingwahybrid.infrastructure.security.workers.managers

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.example.bingwahybrid.infrastructure.security.workers.TokenRefreshWorker
import java.util.concurrent.TimeUnit

object TokenRefreshWorkManager {
    private const val WORK_NAME = "TokenRefreshWork"
    private const val REFRESH_INTERVAL_MINUTES = 30L

    fun scheduleTokenRefresh(context: Context) {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val workRequest = PeriodicWorkRequestBuilder<TokenRefreshWorker>(
            REFRESH_INTERVAL_MINUTES, TimeUnit.MINUTES
        )
            .setConstraints(constraints)
            .build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            workRequest
        )
    }

    fun cancelTokenRefresh(context: Context) {
        WorkManager.getInstance(context).cancelUniqueWork(WORK_NAME)
    }
}

