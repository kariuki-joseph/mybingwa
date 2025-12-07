package com.example.bingwahybrid.data.offers.workers.managers

import android.content.Context
import androidx.work.*
import com.example.bingwahybrid.data.offers.workers.OfferSyncWorker

object OfferSyncWorkManager {
    private const val WORK_NAME = "OFFER_SYNC"

    fun scheduleSync(context: Context) {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val syncRequest = OneTimeWorkRequestBuilder<OfferSyncWorker>()
            .setConstraints(constraints)
            .build()

        WorkManager.getInstance(context).enqueueUniqueWork(
            WORK_NAME,
            ExistingWorkPolicy.APPEND,
            syncRequest
        )
    }
}
