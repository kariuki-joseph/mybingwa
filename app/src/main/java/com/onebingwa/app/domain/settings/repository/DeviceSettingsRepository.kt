package com.onebingwa.app.domain.settings.repository

interface DeviceSettingsRepository {
    fun isAutoTimeEnabled(): Boolean
    fun isInternetAvailable(): Boolean
}