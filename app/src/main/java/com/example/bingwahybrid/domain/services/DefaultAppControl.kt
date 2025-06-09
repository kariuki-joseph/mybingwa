package com.example.bingwahybrid.domain.services

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat
import com.example.bingwahybrid.domain.enums.AppSetting
import com.example.bingwahybrid.domain.enums.AppState
import com.example.bingwahybrid.domain.repository.SettingsRepository
import com.example.bingwahybrid.domain.repository.TransactionRepository
import com.example.bingwahybrid.domain.services.interfaces.AppControl
import com.example.bingwahybrid.domain.usecase.DialPausedTransactionsUseCase
import com.example.bingwahybrid.domain.usecase.DialSkippedTransactionsUseCase
import com.example.bingwahybrid.domain.usecase.validation.ValidateStartupUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

class DefaultAppControl @Inject constructor(
    private val context: Context,
    private val settingsRepository: SettingsRepository,
    private val validateStartupUseCase: ValidateStartupUseCase,
    private val dialSkippedTransactionsUseCase: DialSkippedTransactionsUseCase,
    private val dialPausedTransactionsUseCase: DialPausedTransactionsUseCase,
    private val transactionRepository: TransactionRepository
) : AppControl {

    // Use a proper MutableStateFlow and expose it as a StateFlow
    private val _appState = MutableStateFlow(AppState.STATE_STOPPED)
    override val appState: StateFlow<AppState> = _appState.asStateFlow()

    override suspend fun syncAppStatus() {
        CoroutineScope(Dispatchers.IO).launch {
            val isSmsProcessingActive = isServiceRunning(context, SmsProcessingService::class.java)
            val isUssdDialerActive = isServiceRunning(context, UssdDialerService::class.java)

            val newState = when {
                isSmsProcessingActive && isUssdDialerActive -> AppState.STATE_RUNNING
                isSmsProcessingActive -> AppState.STATE_PAUSED
                else -> AppState.STATE_STOPPED
            }

            _appState.value = newState
            settingsRepository.saveSetting(AppSetting.APP_STATE, newState.name)
        }
    }

    init {
        initializeAppState()
    }

    override suspend fun startApp() {
        validateStartupUseCase()
        settingsRepository.saveSetting(AppSetting.APP_STATE, AppState.STATE_RUNNING.name)
        _appState.value = AppState.STATE_RUNNING
        startService()
        dialSkippedTransactionsUseCase()
    }

    override suspend fun pauseApp() {
        settingsRepository.saveSetting(AppSetting.APP_STATE, AppState.STATE_PAUSED.name)
        _appState.value = AppState.STATE_PAUSED
        stopUssdDialerService()
    }

    override suspend fun resumeApp() {
        validateStartupUseCase()
        settingsRepository.saveSetting(AppSetting.APP_STATE, AppState.STATE_RUNNING.name)
        _appState.value = AppState.STATE_RUNNING
        dialSkippedTransactionsUseCase()
        dialPausedTransactionsUseCase()
    }

    override suspend fun stopApp() {
        settingsRepository.saveSetting(AppSetting.APP_STATE, AppState.STATE_STOPPED.name)
        _appState.value = AppState.STATE_STOPPED
        stopSmsProcessingService()
        stopUssdDialerService()
    }

    private fun initializeAppState() {
        CoroutineScope(Dispatchers.IO).launch {
            var savedAppState = settingsRepository.getSetting(AppSetting.APP_STATE)
            if (savedAppState.isBlank()) savedAppState = AppState.STATE_STOPPED.name
            val appState = AppState.valueOf(savedAppState)
            _appState.value = appState
            transactionRepository.cleanupTransactions()
        }
    }

    private fun startService() {
        val smsProcessingServiceIntent = Intent(context, SmsProcessingService::class.java)
        ContextCompat.startForegroundService(context, smsProcessingServiceIntent)
    }

    private fun stopSmsProcessingService() {
        val smsProcessingServiceIntent = Intent(context, SmsProcessingService::class.java)
        context.stopService(smsProcessingServiceIntent)
    }

    private fun stopUssdDialerService() {
        val dialerServiceIntent = Intent(context, UssdDialerService::class.java)
        context.stopService(dialerServiceIntent)
    }

    private fun isServiceRunning(context: Context, serviceClass: Class<*>): Boolean {
        val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        @Suppress("DEPRECATION")
        return activityManager.getRunningServices(Int.MAX_VALUE)
            .any { it.service.className == serviceClass.name }
    }
}
