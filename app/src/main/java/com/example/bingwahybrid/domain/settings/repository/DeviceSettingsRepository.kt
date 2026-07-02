package com.example.bingwahybrid.domain.settings.repository

interface DeviceSettingsRepository {
    fun isAutoTimeEnabled(): Boolean
    fun isInternetAvailable(): Boolean
}