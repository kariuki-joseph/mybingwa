package com.onebingwa.app.settings.application

import com.onebingwa.app.domain.enums.AppSetting
import com.onebingwa.app.domain.enums.ProcessingMode
import com.onebingwa.app.settings.domain.repository.AccessibilitySettingsRepository
import com.onebingwa.app.settings.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Application-layer entry point for settings.
 */
@Singleton
class SettingsFacade @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val accessibilitySettingsRepository: AccessibilitySettingsRepository,
) {
    val processingMode: StateFlow<ProcessingMode> = settingsRepository.processingMode
    val isAccessibilityServiceEnabled: StateFlow<Boolean> =
        accessibilitySettingsRepository.isAccessibilityServiceEnabled

    suspend fun getSetting(setting: AppSetting): String {
        return settingsRepository.getSetting(setting)
    }

    suspend fun setProcessingMode(mode: ProcessingMode) {
        settingsRepository.setProcessingMode(mode)
    }

    suspend fun refreshAccessibilityStatus() {
        accessibilitySettingsRepository.requestAccessibilityStatus()
    }

    suspend fun requestOpenAccessibilitySettings() {
        accessibilitySettingsRepository.requestOpenAccessibilitySettings()
    }
}
