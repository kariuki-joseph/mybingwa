package com.example.bingwahybrid.domain.services.interfaces

interface AppControl : AppStateProvider {
    suspend fun syncAppStatus()
    suspend fun startApp()
    suspend fun pauseApp()
    suspend fun resumeApp()
    suspend fun stopApp()
}