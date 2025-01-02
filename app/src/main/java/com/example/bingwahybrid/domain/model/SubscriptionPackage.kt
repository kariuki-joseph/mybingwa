package com.example.bingwahybrid.domain.model

import com.example.bingwahybrid.domain.enums.SubscriptionType
import java.util.UUID

data class SubscriptionPackage(
    val id: UUID,
    val name: String,
    val price: Int,
    val description: String,
    val limit: Long,
    val type: SubscriptionType,
    val updatedAt: Long? = null
)