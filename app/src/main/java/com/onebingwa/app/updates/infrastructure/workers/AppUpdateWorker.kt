package com.onebingwa.app.updates.infrastructure.workers

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.onebingwa.app.data.di.WorkerEntryPoint
import com.onebingwa.app.updates.domain.repository.AppUpdateRepository
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class AppUpdateWorker @Inject constructor(
    context: Context,
    workerParams: WorkerParameters,
) : CoroutineWorker(context, workerParams) {

    private val appUpdateRepository: AppUpdateRepository

    init {
        val entryPoint = EntryPointAccessors.fromApplication(context, WorkerEntryPoint::class.java)
        appUpdateRepository = entryPoint.appUpdateRepository()
    }

    override suspend fun doWork(): Result {
        return withContext(Dispatchers.IO) {
            try {
                appUpdateRepository.checkForUpdates()
                Result.success()
            } catch (e: Exception) {
                Result.failure(workDataOf("error" to e.localizedMessage))
            }
        }
    }
}