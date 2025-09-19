package com.example.bingwahybrid.domain.services

import com.example.bingwahybrid.domain.engine.UssdDialerService
import com.example.bingwahybrid.domain.enums.AppSetting
import com.example.bingwahybrid.domain.enums.AppState
import com.example.bingwahybrid.domain.repository.SettingsRepository
import com.example.bingwahybrid.domain.services.interfaces.AppControl
import com.example.bingwahybrid.domain.usecase.validation.ValidateStartupUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

class DefaultAppControl @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val validateStartupUseCase: ValidateStartupUseCase,
) : AppControl {
    private val _appState = MutableStateFlow(AppState.STATE_STOPPED)
    override val appState: StateFlow<AppState> = _appState.asStateFlow()

    override suspend fun syncAppStatus() {
        CoroutineScope(Dispatchers.IO).launch {
            val isSmsProcessingActive = SmsProcessingService.isRunning
            val isUssdDialerActive = UssdDialerService.isRunning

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
    }

    override suspend fun pauseApp() {
        settingsRepository.saveSetting(AppSetting.APP_STATE, AppState.STATE_PAUSED.name)
        _appState.value = AppState.STATE_PAUSED
    }

    override suspend fun resumeApp() {
        validateStartupUseCase()
        settingsRepository.saveSetting(AppSetting.APP_STATE, AppState.STATE_RUNNING.name)
        _appState.value = AppState.STATE_RUNNING
    }

    override suspend fun stopApp() {
        settingsRepository.saveSetting(AppSetting.APP_STATE, AppState.STATE_STOPPED.name)
        _appState.value = AppState.STATE_STOPPED
    }

    private fun initializeAppState() {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                var savedAppState = settingsRepository.getSetting(AppSetting.APP_STATE)
                if (savedAppState.isBlank()) savedAppState = AppState.STATE_STOPPED.name
                val appState = AppState.valueOf(savedAppState)
                _appState.value = appState
            } catch (e: Exception) {
                settingsRepository.saveSetting(AppSetting.APP_STATE, AppState.STATE_STOPPED.name)
                _appState.value = AppState.STATE_STOPPED
            }
        }
    }
}
