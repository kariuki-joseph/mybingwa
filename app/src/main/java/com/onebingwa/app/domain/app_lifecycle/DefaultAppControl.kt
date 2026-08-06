package com.onebingwa.app.domain.app_lifecycle

import com.onebingwa.app.domain.app_lifecycle.interfaces.AppControl
import com.onebingwa.app.domain.enums.AppSetting
import com.onebingwa.app.domain.enums.AppState
import com.onebingwa.app.domain.settings.repository.SettingsRepository
import com.onebingwa.app.domain.security.exceptions.TokenExpiredException
import com.onebingwa.app.domain.validation.usecase.ValidateStartupUseCase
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

    init {
        initializeAppState()
    }

    override suspend fun startApp() {
        try {
            validateStartupUseCase()
            settingsRepository.saveSetting(AppSetting.APP_STATE, AppState.STATE_RUNNING.name)
            _appState.value = AppState.STATE_RUNNING
        } catch (e: TokenExpiredException) {
            throw e
        } catch (e: Exception) {
            throw e
        }
    }

    override suspend fun pauseApp() {
        settingsRepository.saveSetting(AppSetting.APP_STATE, AppState.STATE_PAUSED.name)
        _appState.value = AppState.STATE_PAUSED
    }

    override suspend fun resumeApp() {
        try {
            validateStartupUseCase()
            settingsRepository.saveSetting(AppSetting.APP_STATE, AppState.STATE_RUNNING.name)
            _appState.value = AppState.STATE_RUNNING
        } catch (e: TokenExpiredException) {
            throw e
        } catch (e: Exception) {
            throw e
        }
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
            } catch (_: Exception) {
                settingsRepository.saveSetting(AppSetting.APP_STATE, AppState.STATE_STOPPED.name)
                _appState.value = AppState.STATE_STOPPED
            }
        }
    }
}