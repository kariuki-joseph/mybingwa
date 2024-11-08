package com.example.bingwahybrid.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.bingwahybrid.data.model.Subscription
import java.util.UUID

@Entity(tableName = "subscriptions")
data class SubscriptionEntity (
    @PrimaryKey
    override val id: UUID = UUID.randomUUID(),
    override val name: String,
    override val price: Int,
    override val description: String,
    @ColumnInfo(defaultValue = "0")
    override val isSubscribed: Boolean = false,
    override val expiryTime: Long? = null
): Subscription