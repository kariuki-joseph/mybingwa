package com.onebingwa.app.domain.app_lifecycle

import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat
import com.onebingwa.app.domain.engine.UssdDialerService
import com.onebingwa.app.domain.enums.AppState
import com.onebingwa.app.domain.transactions.repository.OngoingTransactionsRepository
import com.onebingwa.app.domain.transactions.repository.TransactionRepository
import com.onebingwa.app.infrastructure.messaging.FcmTokenRegistrationHelper
import com.onebingwa.app.infrastructure.sms.services.SmsProcessingService
import com.onebingwa.app.domain.app_lifecycle.interfaces.AppControl
import com.onebingwa.app.domain.sms.repository.ReceivedSmsCache
import com.onebingwa.app.domain.transactions.usecases.DialPausedTransactionsUseCase
import com.onebingwa.app.domain.transactions.usecases.DialSkippedTransactionsUseCase
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

private const val TAG = "AppLifecycleManager"

@Singleton
class AppLifecycleManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val appControl: AppControl,
    private val transactionRepository: TransactionRepository,
    private val ongoingTransactionsRepository: OngoingTransactionsRepository,
    private val dialSkippedTransactionsUseCase: DialSkippedTransactionsUseCase,
    private val dialPausedTransactionsUseCase: DialPausedTransactionsUseCase,
    private val fcmTokenRegistrationHelper: FcmTokenRegistrationHelper,
    private val receivedSmsCache: ReceivedSmsCache
) {
    private var previousAppState: AppState? = null

    fun start() {
        CoroutineScope(Dispatchers.Default).launch {
            appControl.appState.collect { appState ->
                when (appState) {
                    AppState.STATE_RUNNING -> {
                        if (previousAppState != AppState.STATE_RUNNING) {
                            startSmsProcessingService()
                            startUssdDialerService()
                            dialSkippedTransactionsUseCase()
                            dialPausedTransactionsUseCase()
                            fcmTokenRegistrationHelper.registerFcmToken()
                        }
                    }

                    AppState.STATE_PAUSED -> {
                        if (previousAppState != AppState.STATE_PAUSED) {
                            stopUssdDialerService()
                            receivedSmsCache.clear()
                        }
                    }

                    AppState.STATE_STOPPED -> {
                        ongoingTransactionsRepository.clear()
                        transactionRepository.cleanupTransactions()
                        stopSmsProcessingService()
                        stopUssdDialerService()
                        receivedSmsCache.clear()
                    }
                }
                previousAppState = appState
            }
        }
    }


    private fun startUssdDialerService() {
        if (UssdDialerService.isRunning) {
            return
        }

        val dialerServiceIntent = Intent(context, UssdDialerService::class.java)
        ContextCompat.startForegroundService(context, dialerServiceIntent)
    }

    private fun stopUssdDialerService() {
        val dialerServiceIntent = Intent(context, UssdDialerService::class.java)
        context.stopService(dialerServiceIntent)
    }

    private fun startSmsProcessingService() {
        if (SmsProcessingService.isRunning) {
            return
        }

        val smsProcessingServiceIntent = Intent(context, SmsProcessingService::class.java)
        ContextCompat.startForegroundService(context, smsProcessingServiceIntent)
    }

    private fun stopSmsProcessingService() {
        val smsProcessingServiceIntent = Intent(context, SmsProcessingService::class.java)
        context.stopService(smsProcessingServiceIntent)
    }

}