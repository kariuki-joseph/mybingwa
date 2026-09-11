package com.onebingwa.app.testutil.fakes

import com.onebingwa.app.domain.enums.AppSetting
import com.onebingwa.app.domain.enums.ProcessingMode
import com.onebingwa.app.settings.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class FakeSettingsRepository : SettingsRepository {
    private val values = mutableMapOf<AppSetting, String>()
    private val _processingMode = MutableStateFlow(ProcessingMode.HYBRID)

    override val processingMode: StateFlow<ProcessingMode> = _processingMode.asStateFlow()

    fun reset() {
        values.clear()
        _processingMode.value = ProcessingMode.HYBRID
    }

    fun set(setting: AppSetting, value: String) {
        values[setting] = value
    }

    override suspend fun saveSetting(setting: AppSetting, value: String) {
        values[setting] = value
    }

    override suspend fun getSetting(setting: AppSetting): String = values[setting] ?: "false"

    override suspend fun setOnBoardingCompleted() {
        set(AppSetting.DB_INITIALIZED, "true")
    }

    override suspend fun isOnBoardingCompleted(): Boolean =
        getSetting(AppSetting.DB_INITIALIZED).toBoolean()

    override suspend fun getProcessingMode(): ProcessingMode = _processingMode.value

    override suspend fun setProcessingMode(processingMode: ProcessingMode) {
        _processingMode.value = processingMode
    }
}
