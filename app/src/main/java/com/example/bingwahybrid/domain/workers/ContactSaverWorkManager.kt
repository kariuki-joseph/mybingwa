package com.example.bingwahybrid.domain.workers

import android.content.Context
import androidx.work.*
import java.util.concurrent.TimeUnit

object ContactSaverWorkerManager {
    private const val WORK_NAME = "ContactSaverWorker"

    fun scheduleContactSaverWorker(context: Context) {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val request = PeriodicWorkRequestBuilder<SaveContactsWorker>(1, TimeUnit.HOURS)
            .setConstraints(constraints)
            .build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            request
        )
    }

    fun cancelContactSaverWorker(context: Context) {
        WorkManager.getInstance(context).cancelUniqueWork(WORK_NAME)
    }
}
