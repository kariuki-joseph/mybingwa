package com.onebingwa.app.data.account.repository

import com.onebingwa.app.data.local.dao.AccountHealthDao
import com.onebingwa.app.data.mappers.toDomain
import com.onebingwa.app.data.mappers.toEntity
import com.onebingwa.app.offers.infrastructure.mapper.toDomain
import com.onebingwa.app.offers.infrastructure.mapper.toEntity
import com.onebingwa.app.domain.enums.AccountHealthStatus
import com.onebingwa.app.domain.model.AccountHealth
import com.onebingwa.app.domain.account.repository.AccountHealthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

class AccountHealthRepositoryImpl @Inject constructor(
    private val accountHealthDao: AccountHealthDao,
) : AccountHealthRepository {

    private companion object {
        const val ALLOWED_TIME_DIFFERENCE = 5 * 60 * 1000L // 5 minutes
    }

    private val _accountHealthStatus = MutableStateFlow(AccountHealthStatus.HEALTHY)
    override val accountHealthStatus: StateFlow<AccountHealthStatus> = _accountHealthStatus.asStateFlow()

    override suspend fun saveAccountHealth(health: AccountHealth) {
        accountHealthDao.insertOrUpdate(health.toEntity())
        _accountHealthStatus.value = health.healthStatus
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
