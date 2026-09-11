package com.onebingwa.app.domain.app_lifecycle

import com.onebingwa.app.domain.app_lifecycle.interfaces.AppControl
import com.onebingwa.app.domain.enums.AppState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicBoolean
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AppLifecycleManager @Inject constructor(
    private val appControl: AppControl,
    private val runtimeServices: AppRuntimeServices,
    private val applicationScope: CoroutineScope,
    private val userUnlockChecker: UserUnlockChecker = UserUnlockChecker { true },
) {
    private val started = AtomicBoolean(false)
    private var previousAppState: AppState? = null

    fun start() {
        if (!userUnlockChecker.isUserUnlocked()) return
        if (!started.compareAndSet(false, true)) return
        applicationScope.launch {
            appControl.restorePersistedState()
            appControl.appState.collect { appState ->
                apply(appState)
            }
        }
    }

    private suspend fun apply(appState: AppState) {
        when (appState) {
            AppState.STATE_RUNNING -> {
                if (previousAppState != AppState.STATE_RUNNING) {
                    runtimeServices.startRuntime()
                }
            }

            AppState.STATE_PAUSED -> {
                if (previousAppState != AppState.STATE_PAUSED) {
                    runtimeServices.pauseRuntime()
                }
            }

            AppState.STATE_STOPPED -> {
                if (previousAppState != AppState.STATE_STOPPED) {
                    runtimeServices.stopRuntime(wipeWork = previousAppState != null)
                }
            }
        }
        previousAppState = appState
    }
}
