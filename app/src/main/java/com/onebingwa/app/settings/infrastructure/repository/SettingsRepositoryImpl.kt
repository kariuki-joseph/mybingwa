package com.onebingwa.app.settings.infrastructure.repository

import android.content.Context
import android.provider.Settings
import android.util.Log
import com.onebingwa.app.data.local.preferences.SecurePreferencesManager
import com.onebingwa.app.domain.enums.AppSetting
import com.onebingwa.app.domain.enums.ProcessingMode
import com.onebingwa.app.settings.domain.repository.SettingsRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

private const val TAG = "SettingsRepositoryImpl"

@Singleton
class SettingsRepositoryImpl @Inject constructor(
    private val preferencesManager: SecurePreferencesManager,
    @ApplicationContext private val context: Context,
) : SettingsRepository {
    private val _processingMode = MutableStateFlow(ProcessingMode.EXPRESS)
    override val processingMode: StateFlow<ProcessingMode> = _processingMode.asStateFlow()

    override suspend fun saveSetting(setting: AppSetting, value: String) {
        preferencesManager.putString(setting.name, value)
    }

    override suspend fun getSetting(setting: AppSetting): String {
        return preferencesManager.getString(setting.name) ?: ""
    }

    override suspend fun setProcessingMode(processingMode: ProcessingMode) {
        try {
            preferencesManager.putString(AppSetting.APP_PROCESSING_MODE.name, processingMode.name)
            _processingMode.value = processingMode
        } catch (e: Exception) {
            Log.e(TAG, "setProcessingMode", e)
            throw e
        }
    }

    override suspend fun getProcessingMode(): ProcessingMode {
        return try {
            val raw = preferencesManager.getString(AppSetting.APP_PROCESSING_MODE.name)
                ?: return ProcessingMode.EXPRESS.also { _processingMode.value = it }
            ProcessingMode.valueOf(raw).also { _processingMode.value = it }
        } catch (e: Exception) {
            Log.e(TAG, "getProcessingMode", e)
            ProcessingMode.EXPRESS.also { _processingMode.value = it }
        }
    }

    override fun isAutoTimeEnabled(): Boolean {
        return Settings.Global.getInt(context.contentResolver, Settings.Global.AUTO_TIME, 0) == 1
    }
}
