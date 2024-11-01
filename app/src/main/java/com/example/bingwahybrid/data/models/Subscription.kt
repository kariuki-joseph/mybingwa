package com.example.bingwahybrid.data.models

import java.util.UUID

interface Subscription {
    val id: UUID
    val name: String
    val price: Int
    val description: String
    val isSubscribed: Boolean
    val expiryTime: Long?
}