package com.example.bingwahybrid.domain.usecase.customer

import android.content.Context
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.example.bingwahybrid.domain.workers.SaveContactsWorker
import javax.inject.Inject

class EnqueueSaveContactWorkUseCase @Inject constructor(
    private val context: Context,
) {
    operator fun invoke(phone: String) {
        val input = workDataOf("phone" to phone)

        val request = OneTimeWorkRequestBuilder<SaveContactsWorker>()
            .setInputData(input)
            .build()

        WorkManager.getInstance(context).enqueueUniqueWork(
            "SaveContactWork_$phone",
            ExistingWorkPolicy.REPLACE,
            request
        )
    }
}
