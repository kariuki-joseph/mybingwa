package com.example.bingwahybrid.domain.features.model

import com.example.bingwahybrid.domain.enums.SubscriptionType

data class FeaturePass(
    val id: String,
    val name: String,
    val description: String,
    val limit: Double,
    val price: Int,
    val type: SubscriptionType = SubscriptionType.UNLIMITED,
    val isActive: Boolean
)