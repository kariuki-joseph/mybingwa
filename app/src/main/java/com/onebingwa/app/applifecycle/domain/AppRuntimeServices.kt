package com.onebingwa.app.applifecycle.domain

import android.content.Context
import android.content.Intent
import android.util.Log
import com.onebingwa.app.kubelet.infrastructure.KubeletService
import com.onebingwa.app.messaging.infrastructure.fcm.FcmTokenRegistrationHelper
import com.onebingwa.app.overlay.infrastructure.FloatingBubbleService
import com.onebingwa.app.worker.application.ports.outbound.WorkerCredentialPort
import com.onebingwa.app.sms.domain.repository.ReceivedSmsCache
import com.onebingwa.app.sms.infrastructure.services.SmsProcessingService
import com.onebingwa.app.transactions.domain.repository.OngoingTransactionsRepository
import com.onebingwa.app.transactions.domain.repository.TransactionRepository
import com.onebingwa.app.transactions.domain.usecases.DialPausedTransactionsUseCase
import com.onebingwa.app.transactions.domain.usecases.DialSkippedTransactionsUseCase
import com.onebingwa.app.transactions.engine.UssdDialerService
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

interface AppRuntimeServices {
    suspend fun startRuntime()
    suspend fun pauseRuntime()
    suspend fun stopRuntime(wipeWork: Boolean)
}

@Singleton
class AndroidAppRuntimeServices @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val transactionRepository: TransactionRepository,
    private val ongoingTransactionsRepository: OngoingTransactionsRepository,
    private val dialSkippedTransactionsUseCase: DialSkippedTransactionsUseCase,
    private val dialPausedTransactionsUseCase: DialPausedTransactionsUseCase,
    private val fcmTokenRegistrationHelper: FcmTokenRegistrationHelper,
    private val receivedSmsCache: ReceivedSmsCache,
    private val workerCredentials: WorkerCredentialPort,
) : AppRuntimeServices {

    override suspend fun startRuntime() {
        ensureKubelet()
        FloatingBubbleService.start(context)
        dialSkippedTransactionsUseCase()
        dialPausedTransactionsUseCase()
        fcmTokenRegistrationHelper.registerFcmToken()
    }

    override suspend fun pauseRuntime() {
        FloatingBubbleService.stop(context)
        ensureKubelet()
        stopUssdDialerService()
        receivedSmsCache.clear()
    }

    override suspend fun stopRuntime(wipeWork: Boolean) {
        FloatingBubbleService.stop(context)
        if (wipeWork) {
            ongoingTransactionsRepository.clear()
            transactionRepository.cleanupTransactions()
        }
        stopSmsProcessingService()
        stopUssdDialerService()
        KubeletService.stop(context)
        receivedSmsCache.clear()
    }

    private fun ensureKubelet() {
        if (!workerCredentials.hasWorkerCredential()) {
            Log.i(TAG, "Skip Kubelet — no group credential yet")
            return
        }
        KubeletService.start(context)
    }

    private fun stopUssdDialerService() {
        context.stopService(Intent(context, UssdDialerService::class.java))
    }

    private fun stopSmsProcessingService() {
        context.stopService(Intent(context, SmsProcessingService::class.java))
    }

    private companion object {
        const val TAG = "AppRuntimeServices"
    }
}
