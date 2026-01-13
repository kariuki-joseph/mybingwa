package com.example.bingwahybrid.infrastructure.engagebot.workers.managers

import android.content.Context
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.example.bingwahybrid.domain.engagebot.model.EngageBotDefaults
import com.example.bingwahybrid.infrastructure.engagebot.workers.EngageBotTimeoutWorker
import java.util.UUID
import java.util.concurrent.TimeUnit

object EngageBotTimeoutWorkManager {
    private const val WORK_NAME_PREFIX = "engage-work-"

    fun scheduleTimeoutWorker(context: Context, transactionId: UUID) {
        val workName = "$WORK_NAME_PREFIX$transactionId"
        
        val inputData = androidx.work.Data.Builder()
            .putString(EngageBotTimeoutWorker.TRANSACTION_ID, transactionId.toString())
            .build()

        val workRequest = OneTimeWorkRequestBuilder<EngageBotTimeoutWorker>()
            .setInitialDelay(EngageBotDefaults.SESSION_TIMEOUT_MINS.toLong(), TimeUnit.MINUTES)
            .setInputData(inputData)
            .build()

        WorkManager.getInstance(context).enqueueUniqueWork(
            workName,
            ExistingWorkPolicy.REPLACE,
            workRequest
        )
    }

    fun cancelTimeoutWorker(context: Context, transactionId: UUID) {
        val workName = "$WORK_NAME_PREFIX$transactionId"
        WorkManager.getInstance(context).cancelUniqueWork(workName)
    }
}

