package com.onebingwa.app.domain.features.model

import com.onebingwa.app.domain.enums.SubscriptionType

data class FeaturePass(
    val id: String,
    val name: String,
    val description: String,
    val limit: Double,
    val price: Int,
    val type: SubscriptionType = SubscriptionType.UNLIMITED,
    val isActive: Boolean
)