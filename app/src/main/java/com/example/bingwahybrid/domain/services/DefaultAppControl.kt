package com.example.bingwahybrid.domain.services

import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat
import com.example.bingwahybrid.domain.enums.AppSetting
import com.example.bingwahybrid.domain.enums.AppState
import com.example.bingwahybrid.domain.repository.PrefsRepository
import com.example.bingwahybrid.domain.services.interfaces.AppControl
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

class DefaultAppControl @Inject constructor(
    private val context: Context,
    private val prefsRepository: PrefsRepository,
) : AppControl {

    private var _appState: MutableStateFlow<AppState> = MutableStateFlow(AppState.STATE_STOPPED)
    override val appState: StateFlow<AppState>
        get() = _appState.asStateFlow()

    init {
        initializeAppState()
    }

    override suspend fun startApp() {
        prefsRepository.saveSetting(AppSetting.APP_STATE, AppState.STATE_RUNNING.name)
        _appState.value = AppState.STATE_RUNNING
        startService()
    }

    override suspend fun pauseApp() {
        prefsRepository.saveSetting(AppSetting.APP_STATE, AppState.STATE_PAUSED.name)
        _appState.value = AppState.STATE_PAUSED
        stopUssdDialerService()
    }

    override suspend fun resumeApp() {
        prefsRepository.saveSetting(AppSetting.APP_STATE, AppState.STATE_RUNNING.name)
        _appState.value = AppState.STATE_RUNNING
    }

    override suspend fun stopApp() {
        prefsRepository.saveSetting(AppSetting.APP_STATE, AppState.STATE_STOPPED.name)
        _appState.value = AppState.STATE_STOPPED
        stopService()
        stopUssdDialerService()
    }

    private fun initializeAppState() {
        CoroutineScope(Dispatchers.IO).launch {
            var savedAppState = prefsRepository.getSetting(AppSetting.APP_STATE)
            if (savedAppState.isBlank()) savedAppState = AppState.STATE_STOPPED.name
            val appState = AppState.valueOf(savedAppState)
            _appState.value = appState
        }
    }

    private fun startService() {
        val smsProcessingServiceIntent = Intent(context, SmsProcessingService::class.java)
        ContextCompat.startForegroundService(context, smsProcessingServiceIntent)
    }

    private fun stopService() {
        val smsProcessingServiceIntent = Intent(context, SmsProcessingService::class.java)
        context.stopService(smsProcessingServiceIntent)
    }

    private fun stopUssdDialerService() {
        val dialerServiceIntent = Intent(context, UssdDialerService::class.java)
        context.stopService(dialerServiceIntent)
    }

}