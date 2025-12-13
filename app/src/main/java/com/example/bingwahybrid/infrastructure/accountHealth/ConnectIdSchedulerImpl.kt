package com.example.bingwahybrid.infrastructure.accountHealth

import android.content.Context
import com.example.bingwahybrid.domain.services.ConnectIdScheduler
import com.example.bingwahybrid.infrastructure.accountHealth.workers.managers.GenerateConnectIdWorkManager
import javax.inject.Inject

class ConnectIdSchedulerImpl @Inject constructor(
    private val context: Context
) : ConnectIdScheduler {
    override fun scheduleConnectIdGeneration() {
        GenerateConnectIdWorkManager.scheduleGenerateConnectIdWorker(context)
    }
}