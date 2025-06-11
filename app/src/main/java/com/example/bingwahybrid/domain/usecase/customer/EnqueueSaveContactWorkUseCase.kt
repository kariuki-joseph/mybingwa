package com.example.bingwahybrid.domain.usecase.customer

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import androidx.work.BackoffPolicy
import androidx.work.NetworkType
import com.example.bingwahybrid.domain.workers.SaveContactsWorker
import javax.inject.Inject
import java.util.concurrent.TimeUnit

class EnqueueSaveContactWorkUseCase @Inject constructor(
    private val context: Context,
) {
    operator fun invoke(phone: String) {
        val input = workDataOf("phone" to phone)

        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.NOT_REQUIRED)
            .setRequiresBatteryNotLow(true)
            .build()

        val request = OneTimeWorkRequestBuilder<SaveContactsWorker>()
            .setInputData(input)
            .setConstraints(constraints)
            .setBackoffCriteria(BackoffPolicy.LINEAR, 5, TimeUnit.MINUTES)
            .build()

        WorkManager.getInstance(context).enqueueUniqueWork(
            "SaveContactWork_$phone",
            ExistingWorkPolicy.REPLACE,
            request
        )
    }
}
