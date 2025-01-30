package com.example.bingwahybrid.data.remote.api.request

import com.example.bingwahybrid.domain.enums.SubscriptionType

data class SyncSubscriptionRequest(
    val packageType: SubscriptionType,
    val limit: Long,
)