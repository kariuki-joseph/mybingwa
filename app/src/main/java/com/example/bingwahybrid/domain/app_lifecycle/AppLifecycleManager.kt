package com.example.bingwahybrid.domain.app_lifecycle

import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat
import com.example.bingwahybrid.domain.engine.NewUssdDialerService
import com.example.bingwahybrid.domain.enums.AppState
import com.example.bingwahybrid.domain.repository.TransactionRepository
import com.example.bingwahybrid.domain.services.SmsProcessingService
import com.example.bingwahybrid.domain.services.interfaces.AppControl
import com.example.bingwahybrid.domain.usecase.DialPausedTransactionsUseCase
import com.example.bingwahybrid.domain.usecase.DialSkippedTransactionsUseCase
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

private const val TAG = "AppLifecycleManager"

class AppLifecycleManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val appControl: AppControl,
    private val transactionRepository: TransactionRepository,
    private val dialSkippedTransactionsUseCase: DialSkippedTransactionsUseCase,
    private val dialPausedTransactionsUseCase: DialPausedTransactionsUseCase,
) {
    fun start() {
        CoroutineScope(Dispatchers.Default).launch {
            appControl.appState.collect { appState ->
                when (appState) {
                    AppState.STATE_RUNNING -> {
                        startSmsProcessingService()
                        startUssdDialerService()

                        dialSkippedTransactionsUseCase()
                        dialPausedTransactionsUseCase()
                    }

                    AppState.STATE_PAUSED -> {
                        // Handle paused state logic if any
                    }

                    AppState.STATE_STOPPED -> {
                        transactionRepository.cleanupTransactions()
                        stopSmsProcessingService()
                        stopUssdDialerService()
                    }
                }
            }
        }
    }


    private fun startUssdDialerService() {
        if(NewUssdDialerService.isRunning){
            return
        }

        val dialerServiceIntent = Intent(context, NewUssdDialerService::class.java)
        ContextCompat.startForegroundService(context, dialerServiceIntent)
    }

    private fun stopUssdDialerService() {
        val dialerServiceIntent = Intent(context, NewUssdDialerService::class.java)
        context.stopService(dialerServiceIntent)
    }

    private fun startSmsProcessingService() {
        if(SmsProcessingService.isRunning){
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