package com.example.bingwahybrid.data.repository

import com.example.bingwahybrid.data.dao.PrefsDao
import com.example.bingwahybrid.data.enums.SettingKey
import com.example.bingwahybrid.data.models.SettingEntity
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PreferencesRepository @Inject constructor(
    private val prefsDao: PrefsDao
) {
    suspend fun setSetting(key: SettingKey, value: String) {
        prefsDao.insert(SettingEntity(key, value))
    }

    suspend fun getSetting(key: SettingKey): String {
        return prefsDao.getSetting(key.name)?.value ?: ""
    }
}