package com.example.bingwahybrid.infrastructure.socket.workers.manager

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.example.bingwahybrid.infrastructure.socket.workers.SocketRestartWorker
import java.util.concurrent.TimeUnit

object SocketWorkManager {

    private const val WORK_NAME = "socket_restart_work"

    fun scheduleSocketRestart(context: Context, delaySeconds: Long = 15L) {
        val workRequest = OneTimeWorkRequestBuilder<SocketRestartWorker>()
            .setInitialDelay(delaySeconds, TimeUnit.SECONDS)
            .setBackoffCriteria(
                BackoffPolicy.EXPONENTIAL,
                10,
                TimeUnit.SECONDS
            )
            .build()

        WorkManager.getInstance(context)
            .enqueueUniqueWork(
                WORK_NAME,
                ExistingWorkPolicy.REPLACE,
                workRequest
            )
    }
    
    fun cancelSocketRestart(context: Context) {
        WorkManager.getInstance(context).cancelUniqueWork(WORK_NAME)
    }
}