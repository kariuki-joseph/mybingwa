package com.example.bingwahybrid.infrastructure.socket.workers

import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.bingwahybrid.infrastructure.socket.services.SocketForegroundService

class SocketRestartWorker(
    context: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        val intent = Intent(applicationContext, SocketForegroundService::class.java).apply {
            action = SocketForegroundService.ACTION_CONNECT
        }

        try {
            ContextCompat.startForegroundService(applicationContext, intent)
        } catch (e: Exception) {
            e.printStackTrace()
            return Result.retry()
        }
        
        return Result.success()
    }
}