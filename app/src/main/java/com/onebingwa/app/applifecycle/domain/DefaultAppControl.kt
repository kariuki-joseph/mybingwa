package com.onebingwa.app.applifecycle.domain

import android.util.Log
import com.onebingwa.app.applifecycle.domain.interfaces.AppControl
import com.onebingwa.app.domain.enums.AppSetting
import com.onebingwa.app.domain.enums.AppState
import com.onebingwa.app.settings.domain.repository.SettingsRepository
import com.onebingwa.app.applifecycle.domain.usecase.ValidateStartupUseCase
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject

class DefaultAppControl @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val validateStartupUseCase: ValidateStartupUseCase,
) : AppControl {
    private val _appState = MutableStateFlow(AppState.STATE_STOPPED)
    override val appState: StateFlow<AppState> = _appState.asStateFlow()

    private val restored = CompletableDeferred<Unit>()
    private val mutex = Mutex()

    override suspend fun startApp() {
        awaitRestored()
        validateStartupUseCase()
        persist(AppState.STATE_RUNNING)
    }

    override suspend fun pauseApp() {
        awaitRestored()
        persist(AppState.STATE_PAUSED)
    }

    override suspend fun resumeApp() {
        awaitRestored()
        validateStartupUseCase()
        persist(AppState.STATE_RUNNING)
    }

    override suspend fun stopApp() {
        awaitRestored()
        persist(AppState.STATE_STOPPED)
    }

    override suspend fun restorePersistedState() {
        if (restored.isCompleted) return
        mutex.withLock {
            if (restored.isCompleted) return
            try {
                val saved = settingsRepository.getSetting(AppSetting.APP_STATE)
                val parsed = parsePersistedState(saved)
                if (parsed != null) {
                    _appState.value = parsed
                } else if (saved.isNotBlank()) {
                    Log.w(TAG, "Ignoring invalid persisted APP_STATE: '$saved'")
                }
            } catch (e: Exception) {
                Log.e(TAG, "Failed to restore persisted APP_STATE", e)
            } finally {
                restored.complete(Unit)
            }
        }
    }

    private suspend fun awaitRestored() {
        restored.await()
    }

    private suspend fun persist(state: AppState) {
        awaitRestored()
        mutex.withLock {
            settingsRepository.saveSetting(AppSetting.APP_STATE, state.name)
            _appState.value = state
        }
    }

    companion object {
        private const val TAG = "DefaultAppControl"

        internal fun parsePersistedState(raw: String): AppState? {
            val trimmed = raw.trim()
            if (trimmed.isEmpty()) return null
            return AppState.entries.find { it.name.equals(trimmed, ignoreCase = true) }
        }
    }
}
