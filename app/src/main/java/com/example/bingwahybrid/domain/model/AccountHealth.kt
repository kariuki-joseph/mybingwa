package com.example.bingwahybrid.domain.model

import com.example.bingwahybrid.domain.enums.AccountHealthStatus

data class AccountHealth(
    val id: Int = 1,
    val healthStatus: AccountHealthStatus,
    val serverTime: Long,
    val localTime: Long,
    val lastCheckedAt: Long,
)