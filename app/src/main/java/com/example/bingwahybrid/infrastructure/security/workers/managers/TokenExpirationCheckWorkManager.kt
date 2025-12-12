package com.example.bingwahybrid.infrastructure.security.workers.managers

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.example.bingwahybrid.infrastructure.security.workers.TokenExpirationCheckWorker
import java.util.concurrent.TimeUnit

object TokenExpirationCheckWorkManager {
    private const val WORK_NAME = "TokenExpirationCheckWork"
    private const val IMMEDIATE_WORK_NAME = "TokenExpirationCheckImmediateWork"

    fun scheduleImmediateTokenCheck(context: Context) {
        val constraints = Constraints.Builder()
            .build()

        val immediateWorkRequest = OneTimeWorkRequestBuilder<TokenExpirationCheckWorker>()
            .setConstraints(constraints)
            .build()

        WorkManager.getInstance(context).enqueueUniqueWork(
            IMMEDIATE_WORK_NAME,
            ExistingWorkPolicy.REPLACE,
            immediateWorkRequest
        )
    }

    fun scheduleTokenExpirationCheck(context: Context) {
        val constraints = Constraints.Builder()
            .build()

        val workRequest = PeriodicWorkRequestBuilder<TokenExpirationCheckWorker>(
            20, TimeUnit.MINUTES
        )
            .setConstraints(constraints)
            .build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            WORK_NAME,
            ExistingPeriodicWorkPolicy.CANCEL_AND_REENQUEUE,
            workRequest
        )
    }

    fun cancelTokenExpirationCheck(context: Context) {
        WorkManager.getInstance(context).cancelUniqueWork(WORK_NAME)
        WorkManager.getInstance(context).cancelUniqueWork(IMMEDIATE_WORK_NAME)
    }
}

