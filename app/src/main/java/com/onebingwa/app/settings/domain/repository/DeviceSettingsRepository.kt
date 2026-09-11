package com.onebingwa.app.settings.domain.repository

interface DeviceSettingsRepository {
    fun isAutoTimeEnabled(): Boolean
    fun isInternetAvailable(): Boolean
}