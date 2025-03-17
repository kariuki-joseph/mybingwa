package com.example.bingwahybrid.domain.repository

import com.example.bingwahybrid.domain.enums.AppSetting
import com.example.bingwahybrid.domain.enums.ProcessingMode
import kotlinx.coroutines.flow.StateFlow

interface SettingsRepository {
    val processingMode: StateFlow<ProcessingMode>
    suspend fun saveSetting(setting: AppSetting, value: String)
    suspend fun getSetting(setting: AppSetting): String
    suspend fun setOnBoardingCompleted()
    suspend fun isOnBoardingCompleted(): Boolean
    suspend fun saveAccessToken(token: String)
    fun getAccessToken(): String
    suspend fun getProcessingMode(): ProcessingMode
    suspend fun setProcessingMode(processingMode: ProcessingMode)
}