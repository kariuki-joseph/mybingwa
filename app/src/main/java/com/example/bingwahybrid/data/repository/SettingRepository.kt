package com.example.bingwahybrid.data.repository

import com.example.bingwahybrid.data.dao.SettingDao
import com.example.bingwahybrid.data.enums.SettingKey
import com.example.bingwahybrid.data.models.SettingEntity
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SettingRepository @Inject constructor(
    private val settingDao: SettingDao
) {
    suspend fun setSetting(key: SettingKey, value: String) {
        settingDao.insert(SettingEntity(key, value))
    }

    suspend fun getSetting(key: SettingKey): String {
        return settingDao.getSetting(key.name)?.value ?: ""
    }
}