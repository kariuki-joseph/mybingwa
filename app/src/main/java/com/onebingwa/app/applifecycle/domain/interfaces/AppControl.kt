package com.onebingwa.app.applifecycle.domain.interfaces

import com.onebingwa.app.applifecycle.domain.interfaces.AppStateProvider

interface AppControl : AppStateProvider {
    suspend fun startApp()
    suspend fun pauseApp()
    suspend fun resumeApp()
    suspend fun stopApp()

    /** Load last persisted operational HomeScreenstate before UI or services start. */
    suspend fun restorePersistedState()
}