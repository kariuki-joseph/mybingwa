package com.onebingwa.app.data.local.database

import com.onebingwa.app.domain.enums.AppSetting
import com.onebingwa.app.settings.domain.repository.SettingsRepository

class DatabaseInitializer(
    private val settingsRepository: SettingsRepository,
) {
    suspend fun initialize() {
        val dbInitialized = settingsRepository.getSetting(AppSetting.DB_INITIALIZED).toBoolean()
        if (dbInitialized) return

        initializeDefaultSettings()
        settingsRepository.saveSetting(AppSetting.DB_INITIALIZED, true.toString())
    }

    private suspend fun initializeDefaultSettings() {
        settingsRepository.saveSetting(AppSetting.DIAL_USSD_VIA_SIM_1, "true")
        settingsRepository.saveSetting(AppSetting.SEND_SMS_VIA_SIM_1, "true")
        settingsRepository.saveSetting(AppSetting.AUTO_SAVE_CONTACTS_SUFFIX, "Bingwa")
    }
}
