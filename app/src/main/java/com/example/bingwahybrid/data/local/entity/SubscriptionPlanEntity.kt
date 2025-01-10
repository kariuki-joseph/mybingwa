package com.example.bingwahybrid.data.local.entity

import androidx.room.Entity
import com.example.bingwahybrid.domain.enums.SubscriptionType
import java.util.UUID

@Entity(tableName = "subscription_plans")
data class SubscriptionPlanEntity(
    val subscriptionPackageId: UUID,
    val type: SubscriptionType,
    val expirationTime: Long = System.currentTimeMillis(),
    val remainingTokens: Int = 0
)