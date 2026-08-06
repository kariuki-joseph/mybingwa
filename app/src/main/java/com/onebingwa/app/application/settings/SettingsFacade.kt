package com.onebingwa.app.application.settings

import com.onebingwa.app.domain.auth.models.Agent
import com.onebingwa.app.domain.auth.repository.AuthRepository
import com.onebingwa.app.domain.enums.AppSetting
import com.onebingwa.app.domain.enums.ProcessingMode
import com.onebingwa.app.domain.settings.repository.AccessibilityRepository
import com.onebingwa.app.domain.settings.repository.SettingsRepository
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Application-layer entry point for settings.
 * Intended for non-UI adapters (e.g. WebSocket) to read/update app settings.
 */
@Singleton
class SettingsFacade @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val authRepository: AuthRepository,
    private val accessibilityRepository: AccessibilityRepository,
) {
    val agent: StateFlow<Agent?> = authRepository.agent
    val processingMode: StateFlow<ProcessingMode> = settingsRepository.processingMode
    val isAccessibilityServiceEnabled: StateFlow<Boolean> =
        accessibilityRepository.isAccessibilityServiceEnabled
    val accessibilityStatusFlow: SharedFlow<Boolean> = accessibilityRepository.accessibilityStatusFlow

    suspend fun getSettings(): Map<AppSetting, Boolean> {
        return AppSetting.entries.associateWith { setting ->
            settingsRepository.getSetting(setting).toBoolean()
        }
    }

    suspend fun getSetting(setting: AppSetting): String {
        return settingsRepository.getSetting(setting)
    }

    suspend fun updateSetting(setting: AppSetting, enabled: Boolean) {
        // Mutual exclusion for USSD SIM selection
        if (setting == AppSetting.DIAL_USSD_VIA_SIM_1 && enabled) {
            settingsRepository.saveSetting(AppSetting.DIAL_USSD_VIA_SIM_2, false.toString())
        } else if (setting == AppSetting.DIAL_USSD_VIA_SIM_2 && enabled) {
            settingsRepository.saveSetting(AppSetting.DIAL_USSD_VIA_SIM_1, false.toString())
        }

        // Mutual exclusion for SMS SIM selection
        if (setting == AppSetting.SEND_SMS_VIA_SIM_1 && enabled) {
            settingsRepository.saveSetting(AppSetting.SEND_SMS_VIA_SIM_2, false.toString())
        } else if (setting == AppSetting.SEND_SMS_VIA_SIM_2 && enabled) {
            settingsRepository.saveSetting(AppSetting.SEND_SMS_VIA_SIM_1, false.toString())
        }

        settingsRepository.saveSetting(setting, enabled.toString())
    }

    suspend fun setProcessingMode(mode: ProcessingMode) {
        settingsRepository.setProcessingMode(mode)
    }

    suspend fun getProcessingMode(): ProcessingMode {
        return settingsRepository.getProcessingMode()
    }

    suspend fun refreshAccessibilityStatus() {
        accessibilityRepository.requestAccessibilityStatus()
    }

    suspend fun requestOpenAccessibilitySettings() {
        accessibilityRepository.requestOpenAccessibilitySettings()
    }

    suspend fun refreshAgent() {
        authRepository.getLoggedInAgent()
    }
}
