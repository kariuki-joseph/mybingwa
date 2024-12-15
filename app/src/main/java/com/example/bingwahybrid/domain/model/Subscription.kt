package com.example.bingwahybrid.domain.model

import java.util.UUID

data class Subscription(
    val id: UUID,
    val name: String,
    val price: Int,
    val description: String,
    val duration: Long,
    val isSubscribed: Boolean = false,
    val expiryTime: Long? = System.currentTimeMillis(),
)