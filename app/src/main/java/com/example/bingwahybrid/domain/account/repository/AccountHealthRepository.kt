package com.example.bingwahybrid.domain.account.repository

import com.example.bingwahybrid.domain.enums.AccountHealthStatus
import com.example.bingwahybrid.domain.model.AccountHealth
import kotlinx.coroutines.flow.StateFlow

interface AccountHealthRepository {
    val accountHealthStatus: StateFlow<AccountHealthStatus>
    suspend fun saveAccountHealth(health: AccountHealth)
    suspend fun getLastKnownHealth(): AccountHealth?
    suspend fun getLastKnownServerTime(): Long?
    fun isDeviceBackdated(serverTime: Long): Boolean
}