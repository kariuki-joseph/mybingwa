package com.onebingwa.app.domain.app_lifecycle.interfaces

import com.onebingwa.app.domain.app_lifecycle.interfaces.AppStateProvider

interface AppControl : AppStateProvider {
    suspend fun startApp()
    suspend fun pauseApp()
    suspend fun resumeApp()
    suspend fun stopApp()
}