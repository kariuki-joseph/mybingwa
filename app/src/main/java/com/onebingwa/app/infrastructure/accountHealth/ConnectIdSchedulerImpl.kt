package com.onebingwa.app.infrastructure.accountHealth

import android.content.Context
import com.onebingwa.app.domain.services.ConnectIdScheduler
import com.onebingwa.app.infrastructure.accountHealth.workers.managers.GenerateConnectIdWorkManager
import javax.inject.Inject

class ConnectIdSchedulerImpl @Inject constructor(
    private val context: Context
) : ConnectIdScheduler {
    override fun scheduleConnectIdGeneration() {
        GenerateConnectIdWorkManager.scheduleGenerateConnectIdWorker(context)
    }
}