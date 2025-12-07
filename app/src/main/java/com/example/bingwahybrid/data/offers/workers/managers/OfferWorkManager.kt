package com.example.bingwahybrid.data.offers.workers.managers

import android.content.Context
import androidx.work.*
import com.example.bingwahybrid.data.offers.workers.DeleteOfferWorker
import com.example.bingwahybrid.data.offers.workers.SyncOfferWorker
import java.util.UUID

object OfferWorkManager {
    private const val SYNC_WORK_NAME = "SYNC_OFFER"
    private const val DELETE_WORK_NAME = "DELETE_OFFER"

    private val networkConstraints = Constraints.Builder()
        .setRequiredNetworkType(NetworkType.CONNECTED)
        .build()

    fun scheduleSync(context: Context) {
        val request = OneTimeWorkRequestBuilder<SyncOfferWorker>()
            .setConstraints(networkConstraints)
            .build()

        WorkManager.getInstance(context).enqueueUniqueWork(
            SYNC_WORK_NAME,
            ExistingWorkPolicy.APPEND,
            request
        )
    }

    fun scheduleDelete(context: Context, offerId: UUID) {
        val inputData = Data.Builder()
            .putString(DeleteOfferWorker.OFFER_ID, offerId.toString())
            .build()

        val request = OneTimeWorkRequestBuilder<DeleteOfferWorker>()
            .setConstraints(networkConstraints)
            .setInputData(inputData)
            .build()

        WorkManager.getInstance(context).enqueueUniqueWork(
            "${DELETE_WORK_NAME}_${offerId}",
            ExistingWorkPolicy.REPLACE,
            request
        )
    }
}
