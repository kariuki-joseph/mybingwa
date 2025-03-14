package com.example.bingwahybrid.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.bingwahybrid.domain.enums.AccountHealthStatus

@Entity(tableName = "account_health")
data class AccountHealthEntity(
    @PrimaryKey(autoGenerate = false) val id: Int = 1,
    val healthStatus: AccountHealthStatus,
    val serverTime: Long,
    val localTime: Long,
    val lastCheckedAt: Long,
)
