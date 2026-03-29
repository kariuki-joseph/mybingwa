package com.example.bingwahybrid.infrastructure.contacts.workers

import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

object PhonebookDailySyncWorkManager {
    private const val WORK_NAME = "PhonebookDailyFullSync"

    fun schedule(context: Context) {
        val request = PeriodicWorkRequestBuilder<PhonebookDailySyncWorker>(24, TimeUnit.HOURS)
            .build()
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            request,
        )
    }
}
