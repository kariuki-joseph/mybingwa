package com.example.bingwahybrid.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "subscriptions")
data class SubscriptionEntity(
    @PrimaryKey
    val id: UUID = UUID.randomUUID(),
    val name: String,
    val price: Int,
    val description: String,
    @ColumnInfo(defaultValue = "0")
    val isSubscribed: Boolean = false,
    val expiryTime: Long? = null,
    val updatedAt: Long? = null
)