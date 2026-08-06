package com.onebingwa.app.domain.account.repository

import com.onebingwa.app.domain.enums.AccountHealthStatus
import com.onebingwa.app.domain.model.AccountHealth
import kotlinx.coroutines.flow.StateFlow

interface AccountHealthRepository {
    val accountHealthStatus: StateFlow<AccountHealthStatus>
    suspend fun saveAccountHealth(health: AccountHealth)
    suspend fun getLastKnownHealth(): AccountHealth?
    suspend fun getLastKnownServerTime(): Long?
    fun isDeviceBackdated(serverTime: Long): Boolean
}