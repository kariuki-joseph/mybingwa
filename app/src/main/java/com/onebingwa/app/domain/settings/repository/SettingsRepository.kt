package com.onebingwa.app.domain.settings.repository

import com.onebingwa.app.domain.enums.AppSetting
import com.onebingwa.app.domain.enums.ProcessingMode
import kotlinx.coroutines.flow.StateFlow

interface SettingsRepository {
    val processingMode: StateFlow<ProcessingMode>
    val hybridPortalActive: StateFlow<Boolean>
    suspend fun saveSetting(setting: AppSetting, value: String)
    suspend fun getSetting(setting: AppSetting): String
    suspend fun setOnBoardingCompleted()
    suspend fun isOnBoardingCompleted(): Boolean
    suspend fun getProcessingMode(): ProcessingMode
    suspend fun setProcessingMode(processingMode: ProcessingMode)
}