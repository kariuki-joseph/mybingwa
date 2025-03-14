package com.example.bingwahybrid.data.repository

import com.example.bingwahybrid.data.local.dao.AccountHealthDao
import com.example.bingwahybrid.data.mappers.toDomain
import com.example.bingwahybrid.data.mappers.toEntity
import com.example.bingwahybrid.domain.model.AccountHealth
import com.example.bingwahybrid.domain.repository.AccountHealthRepository
import com.example.bingwahybrid.domain.repository.SettingsRepository
import javax.inject.Inject

class AccountHealthRepositoryImpl @Inject constructor(
    private val accountHealthDao: AccountHealthDao,
    private val settingsRepository: SettingsRepository,
) : AccountHealthRepository {

    private companion object {
        const val ALLOWED_TIME_DIFFERENCE = 5 * 60 * 1000L // 5 minutes
    }

    override suspend fun saveAccountHealth(health: AccountHealth) {
        accountHealthDao.insertOrUpdate(health.toEntity())
    }

    override suspend fun getLastKnownHealth(): AccountHealth? {
        return accountHealthDao.getLastHealthCheck()?.toDomain()
    }

    override suspend fun getLastKnownServerTime(): Long? {
        return accountHealthDao.getLastHealthCheck()?.serverTime
    }

    override fun isDeviceBackdated(serverTime: Long): Boolean {
        val localTime = System.currentTimeMillis()
        return localTime + ALLOWED_TIME_DIFFERENCE < serverTime
    }
}
