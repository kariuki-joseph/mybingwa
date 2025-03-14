package com.example.bingwahybrid.domain.repository

import com.example.bingwahybrid.domain.model.AccountHealth

interface AccountHealthRepository {
    suspend fun saveAccountHealth(health: AccountHealth)
    suspend fun getLastKnownHealth(): AccountHealth?
    suspend fun getLastKnownServerTime(): Long?
    fun isDeviceBackdated(serverTime: Long): Boolean
}
