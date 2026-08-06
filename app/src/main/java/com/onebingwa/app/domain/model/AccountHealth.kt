package com.onebingwa.app.domain.model

import com.onebingwa.app.domain.enums.AccountHealthStatus

data class AccountHealth(
    val id: Int = 1,
    val healthStatus: AccountHealthStatus,
    val serverTime: Long,
    val localTime: Long,
    val lastCheckedAt: Long,
)