package com.example.bingwahybrid.domain.repository

interface DeviceSettingsRepository {
    fun isAutoTimeEnabled(): Boolean
    fun isInternetAvailable(): Boolean
}