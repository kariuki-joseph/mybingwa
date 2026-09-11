package com.onebingwa.app.domain.app_lifecycle

import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.core.content.ContextCompat
import com.onebingwa.app.domain.engine.UssdDialerService
import com.onebingwa.app.domain.sms.repository.ReceivedSmsCache
import com.onebingwa.app.domain.transactions.repository.OngoingTransactionsRepository
import com.onebingwa.app.domain.transactions.repository.TransactionRepository
import com.onebingwa.app.domain.transactions.usecases.DialPausedTransactionsUseCase
import com.onebingwa.app.domain.transactions.usecases.DialSkippedTransactionsUseCase
import com.onebingwa.app.infrastructure.messaging.FcmTokenRegistrationHelper
import com.onebingwa.app.infrastructure.sms.services.SmsProcessingService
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
) : AppRuntimeServices {

    override suspend fun startRuntime() {
        startSmsProcessingService()
        startUssdDialerService()
        dialSkippedTransactionsUseCase()
        dialPausedTransactionsUseCase()
        fcmTokenRegistrationHelper.registerFcmToken()
    }

    override suspend fun pauseRuntime() {
        stopUssdDialerService()
        receivedSmsCache.clear()
    }

    override suspend fun stopRuntime(wipeWork: Boolean) {
        if (wipeWork) {
            ongoingTransactionsRepository.clear()
            transactionRepository.cleanupTransactions()
        }
        stopSmsProcessingService()
        stopUssdDialerService()
        receivedSmsCache.clear()
    }

    private fun startUssdDialerService() {
        if (UssdDialerService.isRunning) return
        startForegroundService(UssdDialerService::class.java, "USSD dialer")
    }

    private fun stopUssdDialerService() {
        context.stopService(Intent(context, UssdDialerService::class.java))
    }

    private fun startSmsProcessingService() {
        if (SmsProcessingService.isRunning) return
        startForegroundService(SmsProcessingService::class.java, "SMS processing")
    }

    private fun stopSmsProcessingService() {
        context.stopService(Intent(context, SmsProcessingService::class.java))
    }

    private fun startForegroundService(service: Class<*>, label: String) {
        try {
            ContextCompat.startForegroundService(context, Intent(context, service))
        } catch (e: Exception) {
            Log.e(TAG, "Failed to start $label service", e)
        }
    }

    private companion object {
        const val TAG = "AppRuntimeServices"
    }
}
