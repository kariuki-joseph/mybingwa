package com.example.bingwahybrid.data.models

import java.util.UUID

data class SubscriptionItem (
    val id: UUID,
    val name: String,
    val description: String,
    val price: Int
)