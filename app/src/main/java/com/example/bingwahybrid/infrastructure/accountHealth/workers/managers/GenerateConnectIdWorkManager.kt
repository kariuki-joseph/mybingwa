package com.example.bingwahybrid.infrastructure.accountHealth.workers.managers

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.example.bingwahybrid.infrastructure.accountHealth.workers.GenerateConnectIdWorker

object GenerateConnectIdWorkManager {
    private const val WORK_NAME = "GenerateConnectIdWork"

    fun scheduleGenerateConnectIdWorker(context: Context) {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val workRequest = OneTimeWorkRequestBuilder<GenerateConnectIdWorker>()
            .setConstraints(constraints)
            .build()

        WorkManager.getInstance(context).enqueueUniqueWork(
            WORK_NAME,
            ExistingWorkPolicy.REPLACE,
            workRequest
        )
    }
}

