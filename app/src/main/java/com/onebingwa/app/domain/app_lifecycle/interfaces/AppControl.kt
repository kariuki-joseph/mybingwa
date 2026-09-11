package com.onebingwa.app.domain.app_lifecycle.interfaces

import com.onebingwa.app.domain.app_lifecycle.interfaces.AppStateProvider

interface AppControl : AppStateProvider {
    suspend fun startApp()
    suspend fun pauseApp()
    suspend fun resumeApp()
    suspend fun stopApp()

    /** Load last persisted operational HomeScreenstate before UI or services start. */
    suspend fun restorePersistedState()
}