package com.example.bingwahybrid.data.local.entity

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
    val duration: Long,
    val isSubscribed: Boolean = false,
    val expiryTime: Long? = null,
    val updatedAt: Long? = null
)