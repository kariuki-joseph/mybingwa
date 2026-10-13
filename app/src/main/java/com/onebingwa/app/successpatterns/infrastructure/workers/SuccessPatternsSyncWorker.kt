package com.onebingwa.app.successpatterns.infrastructure.workers

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.onebingwa.app.data.di.WorkerEntryPoint
import com.onebingwa.app.kubelet.infrastructure.KubeletService
import com.onebingwa.app.successpatterns.application.ports.inbound.RefreshSuccessPatternConfig
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private const val TAG = "SuccessPatternsSyncWorker"

class SuccessPatternsSyncWorker(
    context: Context,
    workerParams: WorkerParameters,
) : CoroutineWorker(context, workerParams) {

    private val refreshSuccessPatternConfig: RefreshSuccessPatternConfig

    init {
        val entryPoint =
            EntryPointAccessors.fromApplication(context, WorkerEntryPoint::class.java)
        refreshSuccessPatternConfig = entryPoint.refreshSuccessPatternConfig()
    }

    override suspend fun doWork(): Result {
        if (!KubeletService.isRunning) {
            Log.d(TAG, "Skip success-patterns sync — kubelet not running")
            return Result.success()
        }

        return withContext(Dispatchers.IO) {
            try {
                refreshSuccessPatternConfig.execute()
                Result.success()
            } catch (e: Exception) {
                Log.w(TAG, "Success patterns sync failed", e)
                Result.retry()
            }
        }
    }
}
