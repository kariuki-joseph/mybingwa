package com.example.bingwahybrid.data.settings.repository

import android.content.ContentResolver
import android.provider.Settings
import com.example.bingwahybrid.domain.settings.repository.DeviceSettingsRepository
import javax.inject.Inject

class DeviceSettingsRepositoryImpl @Inject constructor(
    private val contentResolver: ContentResolver,
) : DeviceSettingsRepository {
    override fun isAutoTimeEnabled(): Boolean {
        return Settings.Global.getInt(contentResolver, Settings.Global.AUTO_TIME, 0) == 1
    }

    override fun isInternetAvailable(): Boolean {
        return true
    }
}
